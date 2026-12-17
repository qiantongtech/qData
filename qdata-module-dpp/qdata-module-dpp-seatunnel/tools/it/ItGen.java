import com.alibaba.fastjson2.JSONObject;
import tech.qiantong.qdata.common.database.constants.DbQueryProperty;
import tech.qiantong.qdata.module.da.api.datasource.dto.DaDatasourceRespDTO;
import tech.qiantong.qdata.module.da.api.service.asset.IDaDatasourceApiService;
import tech.qiantong.qdata.module.dpp.seatunnel.dag.*;
import tech.qiantong.qdata.module.dpp.seatunnel.enums.ExecutionMode;
import tech.qiantong.qdata.module.dpp.service.etl.impl.DppSeaTunnelDagConfServiceImpl;

import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/**
 * 集成测试 conf 生成：读取前端格式的请求 JSON（o_ 开头为离线，r_ 开头为实时），
 * 经严格解析器、DAG 数据源解析器和编译器生成 conf。数据源 id 对应 st-net 网络中的容器。
 */
public class ItGen {
    public static void main(String[] args) throws Exception {
        Path req = Paths.get(args[0]), out = Paths.get(args[1]);
        List<Path> files = new ArrayList<>();
        try (DirectoryStream<Path> ds = Files.newDirectoryStream(req, "*.json")) { ds.forEach(files::add); }
        Collections.sort(files);
        DppSeaTunnelDagConfServiceImpl service = new DppSeaTunnelDagConfServiceImpl(api());
        for (Path f : files) {
            String name = f.getFileName().toString().replace(".json", "");
            ExecutionMode mode = name.startsWith("o") ? ExecutionMode.BATCH : ExecutionMode.STREAMING;
            DagCompileResult res;
            try {
                SeaTunnelDagRequest r = SeaTunnelDagJson.parse(new String(Files.readAllBytes(f), StandardCharsets.UTF_8));
                res = service.compile(r, mode);
            } catch (IllegalArgumentException e) {
                System.out.println(name + "\tfalse\t{}\tPARSE " + e.getMessage());
                continue;
            }
            StringBuilder s = new StringBuilder();
            res.getIssues().forEach(i -> s.append(i.getSeverity()).append(' ').append(i.getCode()).append(' ')
                    .append(i.getNodeId()).append(' ').append(i.getMessage().replace('\n', ' ')).append(" | "));
            System.out.println(name + "\t" + res.isValid() + "\t" + res.getGeneratedTransforms() + "\t" + s);
            if (res.isValid()) Files.write(out.resolve(name + ".conf"), res.getConf().getBytes(StandardCharsets.UTF_8));
        }
    }

    static DaDatasourceRespDTO ds(DbQueryProperty p, String json) {
        if (p != null) { p.setConfig(new LinkedHashMap<>()); p.setDatasourceConfig(new LinkedHashMap<>()); }
        DaDatasourceRespDTO datasource = new DaDatasourceRespDTO() {
            @Override public DbQueryProperty getDbQueryProperty() { return p; }
        };
        if (json == null && p != null) {
            JSONObject stored = new JSONObject();
            stored.put("username", p.getUsername());
            stored.put("password", p.getPassword());
            json = stored.toJSONString();
        }
        datasource.setDatasourceConfig(json);
        return datasource;
    }

    static IDaDatasourceApiService api() {
        Map<Long, DaDatasourceRespDTO> reg = new HashMap<>();
        reg.put(1L, ds(new DbQueryProperty("MySql", "st-it-mysql", "root", "root123", 3306, "shop", null), null));
        reg.put(2L, ds(new DbQueryProperty("PostgreSQL", "st-it-pg", "postgres", "pg123", 5432, "shop", null), null));
        reg.put(3L, ds(new DbQueryProperty("MySql", "st-it-mysql57", "root", "root123", 3306, "legacy", null), null));
        reg.put(4L, ds(new DbQueryProperty("Oracle11", "st-it-oracle", "system", "oracle", 1521, null, "XE"), null));
        reg.put(5L, ds(new DbQueryProperty("DM8", "st-it-dm8", "SYSDBA", "SYSDBA", 5236, "SYSDBA", null), null));
        reg.put(6L, ds(null, "{\"fenodes\":\"st-it-doris-fe:8030\",\"username\":\"root\",\"password\":\"\"}"));
        reg.put(7L, ds(null, "{\"nodeUrls\":[\"st-it-starrocks:8040\"],\"base-url\":\"jdbc:mysql://st-it-starrocks:9030/\",\"username\":\"root\",\"password\":\"\"}"));
        reg.put(8L, ds(null, "{\"bootstrap.servers\":\"st-it-kafka:9092\"}"));
        reg.put(9L, ds(new DbQueryProperty("MySql", "st-it-mongo", null, null, 27017, "shop", null),
                "{\"uri\":\"mongodb://st-it-mongo:27017/?replicaSet=rs0\"}"));
        reg.put(10L, ds(null, "{\"host\":\"st-it-redis\",\"port\":6379}"));
        return (IDaDatasourceApiService) Proxy.newProxyInstance(ItGen.class.getClassLoader(),
                new Class<?>[]{IDaDatasourceApiService.class}, (proxy, method, a) -> reg.get((Long) a[0]));
    }
}

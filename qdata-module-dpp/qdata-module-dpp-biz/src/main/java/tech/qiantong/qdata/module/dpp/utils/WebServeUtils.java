/*
 * This file is part of qData.
 *
 * Copyright (c) 2025-present Jiangsu Qiantong Technology Co., Ltd.
 *
 * Use, reproduction, modification, and distribution of this file are
 * subject to the terms of the LICENSE file in the project root directory.
 *
 * For both commercial and non-commercial use, you must comply with the
 * requirements in LICENSE to retain the qData logo, copyright notices,
 * license notices, and attribution information. Any removal, concealment,
 * obscuring, replacement, or modification of such marks or notices requires
 * a separate commercial license obtained in advance from
 * Jiangsu Qiantong Technology Co., Ltd.
 *
 * When reproducing, modifying, or distributing this file or derivative
 * source code, you must retain this file header notice in its entirety.
 *
 * This notice is a summary of the license terms. The LICENSE file governs
 * the specific rights and obligations.
 *
 * Commercial licensing inquiries: https://docs.qdata.tech/business/policy.html
 */

package tech.qiantong.qdata.module.dpp.utils;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import org.dom4j.Document;
import org.dom4j.Element;
import org.dom4j.io.SAXReader;
import tech.qiantong.qdata.module.dpp.utils.webserver.*;

import java.io.ByteArrayInputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * webServe解析工具
 * @author wang
 * @date 2026/05/06 16:22
 * 下载并解析任意标准 WSDL 文件，自动识别 4 种接口协议：SOAP1.1 / SOAP1.2 / HTTP GET / HTTP POST
 * WSDL 是 WebService 接口的描述 XML 文件，这个工具就是解析该文件，提取接口地址、协议、方法、入参出参并支持自动发起调用。
 **/
public class WebServeUtils {
    // 4种绑定类型常量
    private static final String SOAP11  = "soap11";
    private static final String SOAP12  = "soap12";
    private static final String HTTP_GET  = "httpGet";
    private static final String HTTP_POST = "httpPost";

    private static final String WSDL_SOAP11_NS = "http://schemas.xmlsoap.org/wsdl/soap/";
    private static final String WSDL_SOAP12_NS = "http://schemas.xmlsoap.org/wsdl/soap12/";
    private static final String WSDL_HTTP_NS   = "http://schemas.xmlsoap.org/wsdl/http/";

    // ==================== WSDL 解析 ====================

    /**
     * 解析WSDL并返回实体对象
     *
     * @param wsdlUrl WSDL地址
     * @return WsdlResult 包含所有服务、端口、操作和参数信息的实体对象
     * @throws Exception 解析异常
     */
    @SuppressWarnings("unchecked")
    public static WsdlResult parseWsdl(String wsdlUrl) throws Exception {
        //HTTP GET 请求下载WSDL完整XML文本，超时30秒
        String wsdlXml = HttpRequest.get(wsdlUrl).timeout(30000).execute().body();
        //dom4j创建XML读取器，将WSDL字符串转为流解析成Document对象
        SAXReader saxReader = new SAXReader();
        Document doc = saxReader.read(
                new ByteArrayInputStream(wsdlXml.getBytes(StandardCharsets.UTF_8)));
        Element root = doc.getRootElement();

        //初始化顶层返回实体，存储targetNamespace（目标命名空间，SOAP报文必须）
        WsdlResult result = new WsdlResult();
        result.setTargetNamespace(root.attributeValue("targetNamespace"));

        //分5步解析WSDL五大核心模块
        Map<String, List<Map<String, String>>> schemaElems = parseSchemaElements(root);
        Map<String, List<Map<String, String>>> messages = parseMessages(root);
        Map<String, List<Map<String, Object>>> portTypes = parsePortTypes(root);
        Map<String, BindingInfo> bindings = parseBindings(root);
        List<ServiceInfo> services = parseServices(root);

        // 整合: service → port → binding → portType → message → schema
        for (ServiceInfo svc : services) {
            List<PortInfo> ports = svc.getPorts();
            for (PortInfo port : ports) {
                String bindingRef = localName(port.getBinding());
                BindingInfo binding = bindings.get(bindingRef);
                if (binding == null) continue;

                // 绑定类型
                port.setBindingType(binding.getBindingType());

                // 查找portType中的操作定义
                String ptRef = localName(binding.getType());
                List<Map<String, Object>> ptOps = portTypes.get(ptRef);
                List<BindingOperationInfo> bOps = binding.getOperations();

                List<OperationInfo> mergedOps = new ArrayList<>();
                if (bOps != null && ptOps != null) {
                    for (BindingOperationInfo bOp : bOps) {
                        for (Map<String, Object> ptOp : ptOps) {
                            if (bOp.getName().equals(ptOp.get("name"))) {
                                OperationInfo op = new OperationInfo();
                                op.setName(bOp.getName());

                                // SOAP方式有soapAction
                                if (bOp.getSoapAction() != null) {
                                    op.setSoapAction(bOp.getSoapAction());
                                }
                                // HTTP方式有httpLocation
                                if (bOp.getHttpLocation() != null) {
                                    op.setHttpLocation(bOp.getHttpLocation());
                                }

                                String inMsg = localName((String) ptOp.get("input"));
                                op.setInputParams(resolveParams(inMsg, messages, schemaElems));
                                String outMsg = localName((String) ptOp.get("output"));
                                op.setOutputParams(resolveParams(outMsg, messages, schemaElems));

                                mergedOps.add(op);
                                break;
                            }
                        }
                    }
                }
                port.setOperations(mergedOps);
            }

            // 移除空端口
            ports.removeIf(p -> {
                List<OperationInfo> ops = p.getOperations();
                return ops == null || ops.isEmpty();
            });
        }

        // 移除空服务
        services.removeIf(s -> {
            List<PortInfo> ports = s.getPorts();
            return ports == null || ports.isEmpty();
        });

        result.setServices(services);
        return result;
    }

    // ==================== 工具方法 ====================

    /**
     * 解析Schema中的元素定义
     *
     * @param root WSDL根元素
     * @return Map<元素名称, 参数列表> schema中定义的所有元素及其参数
     */
    static Map<String, List<Map<String, String>>> parseSchemaElements(Element root) {
        Map<String, List<Map<String, String>>> result = new LinkedHashMap<>();
        Map<String, List<Map<String, String>>> complexTypes = new LinkedHashMap<>();

        Element types = childByLocal(root, "types");
        if (types == null) return result;

        for (Object schemaObj : types.elements()) {
            Element schema = (Element) schemaObj;
            if (!"schema".equals(schema.getName())) continue;

            for (Object childObj : schema.elements()) {
                Element child = (Element) childObj;
                if ("complexType".equals(child.getName())) {
                    String name = child.attributeValue("name");
                    if (name != null && !name.isEmpty()) {
                        complexTypes.put(name, extractSequenceFields(child));
                    }
                }
            }
            for (Object childObj : schema.elements()) {
                Element child = (Element) childObj;
                if (!"element".equals(child.getName())) continue;
                String elemName = child.attributeValue("name");
                if (elemName == null || elemName.isEmpty()) continue;

                List<Map<String, String>> params;
                Element ct = childByLocal(child, "complexType");
                if (ct != null) {
                    params = extractSequenceFields(ct);
                } else {
                    String typeRef = child.attributeValue("type");
                    params = (typeRef != null && !typeRef.isEmpty())
                            ? complexTypes.getOrDefault(localName(typeRef), new ArrayList<>())
                            : new ArrayList<>();
                }
                result.put(elemName, params);
            }
        }
        return result;
    }

    /**
     * 提取complexType中的sequence字段
     *
     * @param complexType complexType元素
     * @return 字段列表,每个字段包含name和type属性
     */
    static List<Map<String, String>> extractSequenceFields(Element complexType) {
        List<Map<String, String>> fields = new ArrayList<>();
        Element seq = findDeepByLocal(complexType, "sequence");
        if (seq == null) return fields;
        for (Object childObj : seq.elements()) {
            Element elem = (Element) childObj;
            if (!"element".equals(elem.getName())) continue;
            Map<String, String> field = new LinkedHashMap<>();
            field.put("name", elem.attributeValue("name"));
            field.put("type", elem.attributeValue("type"));
            String minOccurs = elem.attributeValue("minOccurs");
            if (minOccurs != null) field.put("minOccurs", minOccurs);
            fields.add(field);
        }
        return fields;
    }

    /**
     * 解析WSDL中的message定义
     *
     * @param root WSDL根元素
     * @return Map<message名称, part列表> 所有message及其组成部分
     */
    static Map<String, List<Map<String, String>>> parseMessages(Element root) {
        Map<String, List<Map<String, String>>> result = new LinkedHashMap<>();
        for (Object obj : root.elements()) {
            Element msg = (Element) obj;
            if (!"message".equals(msg.getName())) continue;
            String msgName = msg.attributeValue("name");
            List<Map<String, String>> parts = new ArrayList<>();
            for (Object partObj : msg.elements()) {
                Element part = (Element) partObj;
                if (!"part".equals(part.getName())) continue;
                Map<String, String> p = new LinkedHashMap<>();
                p.put("name", part.attributeValue("name"));
                String elem = part.attributeValue("element");
                if (elem != null) p.put("element", elem);
                String type = part.attributeValue("type");
                if (type != null) p.put("type", type);
                parts.add(p);
            }
            result.put(msgName, parts);
        }
        return result;
    }

    /**
     * 解析WSDL中的portType定义
     *
     * @param root WSDL根元素
     * @return Map<portType名称, 操作列表> 所有portType及其操作定义
     */
    static Map<String, List<Map<String, Object>>> parsePortTypes(Element root) {
        Map<String, List<Map<String, Object>>> result = new LinkedHashMap<>();
        for (Object obj : root.elements()) {
            Element pt = (Element) obj;
            if (!"portType".equals(pt.getName())) continue;
            List<Map<String, Object>> ops = new ArrayList<>();
            for (Object opObj : pt.elements()) {
                Element op = (Element) opObj;
                if (!"operation".equals(op.getName())) continue;
                Map<String, Object> info = new LinkedHashMap<>();
                info.put("name", op.attributeValue("name"));
                Element input = childByLocal(op, "input");
                if (input != null) info.put("input", input.attributeValue("message"));
                Element output = childByLocal(op, "output");
                if (output != null) info.put("output", output.attributeValue("message"));
                ops.add(info);
            }
            result.put(pt.attributeValue("name"), ops);
        }
        return result;
    }

    /**
     * 【核心】解析所有4种绑定类型,返回实体对象
     *
     * 通过 binding 子元素的命名空间和标签名判断类型:
     * - soap:binding   → soap11
     * - soap12:binding → soap12
     * - http:binding + verb="GET"  → httpGet
     * - http:binding + verb="POST" → httpPost
     *
     * @param root WSDL根元素
     * @return Map<binding名称, BindingInfo> 所有绑定信息
     */
    static Map<String, BindingInfo> parseBindings(Element root) {
        Map<String, BindingInfo> result = new LinkedHashMap<>();

        for (Object obj : root.elements()) {
            Element binding = (Element) obj;
            if (!"binding".equals(binding.getName())) continue;

            String bindingType = null;
            String verb = null;

            for (Object chObj : binding.elements()) {
                Element ch = (Element) chObj;
                if (!"binding".equals(ch.getName())) continue;

                // 用命名空间URI精确匹配（WSDL规范标准）
                String nsUri = ch.getNamespaceURI();

                if (WSDL_SOAP11_NS.equals(nsUri)) {
                    bindingType = SOAP11;
                } else if (WSDL_SOAP12_NS.equals(nsUri)) {
                    bindingType = SOAP12;
                } else if (WSDL_HTTP_NS.equals(nsUri)) {
                    // HTTP绑定：通过verb属性区分GET和POST
                    verb = ch.attributeValue("verb");
                    if ("GET".equalsIgnoreCase(verb)) {
                        bindingType = HTTP_GET;
                    } else if ("POST".equalsIgnoreCase(verb)) {
                        bindingType = HTTP_POST;
                    }
                }
                // 其他命名空间不认识，跳过
            }

            if (bindingType == null) continue;

            BindingInfo info = new BindingInfo();
            info.setType(binding.attributeValue("type"));
            info.setBindingType(bindingType);

            List<BindingOperationInfo> ops = new ArrayList<>();
            for (Object opObj : binding.elements()) {
                Element op = (Element) opObj;
                if (!"operation".equals(op.getName())) continue;

                BindingOperationInfo opInfo = new BindingOperationInfo();
                opInfo.setName(op.attributeValue("name"));

                for (Object chObj : op.elements()) {
                    Element ch = (Element) chObj;
                    String chNs = ch.getNamespaceURI();

                    // SOAP操作: soapAction属性
                    if (WSDL_SOAP11_NS.equals(chNs) || WSDL_SOAP12_NS.equals(chNs)) {
                        String action = ch.attributeValue("soapAction");
                        if (action != null) opInfo.setSoapAction(action);
                    }
                    // HTTP操作: location属性
                    if (WSDL_HTTP_NS.equals(chNs)) {
                        String location = ch.attributeValue("location");
                        if (location != null) opInfo.setHttpLocation(location);
                    }
                }
                ops.add(opInfo);
            }
            info.setOperations(ops);
            result.put(binding.attributeValue("name"), info);
        }
        return result;
    }

    /**
     * 解析WSDL中的service定义
     *
     * @param root WSDL根元素
     * @return 服务列表,包含所有服务及其端口信息
     */
    static List<ServiceInfo> parseServices(Element root) {
        List<ServiceInfo> services = new ArrayList<>();
        for (Object obj : root.elements()) {
            Element svc = (Element) obj;
            if (!"service".equals(svc.getName())) continue;
            ServiceInfo svcInfo = new ServiceInfo();
            svcInfo.setServiceName(svc.attributeValue("name"));
            List<PortInfo> ports = new ArrayList<>();
            for (Object portObj : svc.elements()) {
                Element port = (Element) portObj;
                if (!"port".equals(port.getName())) continue;
                PortInfo p = new PortInfo();
                p.setPortName(port.attributeValue("name"));
                p.setBinding(port.attributeValue("binding"));
                // endpoint地址（所有类型的address元素都有location属性）
                for (Object chObj : port.elements()) {
                    Element ch = (Element) chObj;
                    String location = ch.attributeValue("location");
                    if (location != null) {
                        p.setEndpoint(location);
                        break;
                    }
                }
                ports.add(p);
            }
            svcInfo.setPorts(ports);
            services.add(svcInfo);
        }
        return services;
    }

    /**
     * 解析消息参数,将message引用转换为具体的参数列表
     *
     * @param msgName message名称
     * @param messages 所有message定义
     * @param schemaElems 所有schema元素定义
     * @return 参数列表,包含name、type、minOccurs等信息
     */
    static List<ParamInfo> resolveParams(
            String msgName,
            Map<String, List<Map<String, String>>> messages,
            Map<String, List<Map<String, String>>> schemaElems) {
        List<ParamInfo> params = new ArrayList<>();
        List<Map<String, String>> parts = messages.get(msgName);
        if (parts == null) return params;
        for (Map<String, String> part : parts) {
            String elemRef = part.get("element");
            if (elemRef != null) {
                List<Map<String, String>> elemParams = schemaElems.get(localName(elemRef));
                if (elemParams != null) {
                    for (Map<String, String> ep : elemParams) {
                        ParamInfo param = new ParamInfo();
                        param.setName(ep.get("name"));
                        param.setType(ep.get("type"));
                        param.setMinOccurs(ep.get("minOccurs"));
                        params.add(param);
                    }
                }
            } else {
                ParamInfo param = new ParamInfo();
                param.setName(part.get("name"));
                param.setType(part.get("type"));
                params.add(param);
            }
        }
        return params;
    }

    // ==================== 4种调用方式 ====================

    /**
     * SOAP 1.1 调用方式
     *
     * @param targetNs 目标命名空间
     * @param endpoint 服务端点地址
     * @param op 操作信息,包含name、soapAction、inputParams
     * @param values 参数值Map,key为参数名,value为参数值
     * @return SOAP响应XML字符串
     */
    @SuppressWarnings("unchecked")
    static String callSoap11(String targetNs, String endpoint,
                             Map<String, Object> op, Map<String, String> values) {
        String opName = (String) op.get("name");
        String soapAction = (String) op.get("soapAction");
        List<Map<String, String>> params =
                (List<Map<String, String>>) op.get("inputParams");

        // 构建SOAP 1.1 XML
        StringBuilder sb = new StringBuilder();
        sb.append("<?xml version=\"1.0\" encoding=\"utf-8\"?>\n");
        sb.append("<soap:Envelope")
                .append(" xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\"")
                .append(" xmlns:xsd=\"http://www.w3.org/2001/XMLSchema\"")
                .append(" xmlns:soap=\"http://schemas.xmlsoap.org/soap/envelope/\">\n");
        sb.append("  <soap:Body>\n");
        sb.append("    <").append(opName).append(" xmlns=\"").append(targetNs).append("\">\n");
        if (params != null) {
            for (Map<String, String> p : params) {
                sb.append("      <").append(p.get("name")).append(">")
                        .append(values.get(p.get("name")))
                        .append("</").append(p.get("name")).append(">\n");
            }
        }
        sb.append("    </").append(opName).append(">\n");
        sb.append("  </soap:Body>\n");
        sb.append("</soap:Envelope>");

        String xml = sb.toString();
        System.out.println("--- SOAP 1.1 请求 ---");
        System.out.println("POST " + endpoint);
        System.out.println("Content-Type: text/xml; charset=utf-8");
        System.out.println("SOAPAction: \"" + soapAction + "\"");
        System.out.println(xml);

        HttpResponse resp = HttpRequest.post(endpoint)
                .header("Content-Type", "text/xml; charset=utf-8")
                .header("SOAPAction", "\"" + soapAction + "\"")
                .body(xml)
                .timeout(30000)
                .execute();

        System.out.println("\n--- SOAP 1.1 响应 (HTTP " + resp.getStatus() + ") ---");
        String body = resp.body();
        System.out.println(body);
        return body;
    }

    /**
     * SOAP 1.2 调用方式
     *
     * @param targetNs 目标命名空间
     * @param endpoint 服务端点地址
     * @param op 操作信息,包含name、soapAction、inputParams
     * @param values 参数值Map,key为参数名,value为参数值
     * @return SOAP响应XML字符串
     */
    @SuppressWarnings("unchecked")
    static String callSoap12(String targetNs, String endpoint,
                             Map<String, Object> op, Map<String, String> values) {
        String opName = (String) op.get("name");
        String soapAction = (String) op.get("soapAction");
        List<Map<String, String>> params =
                (List<Map<String, String>>) op.get("inputParams");

        // 构建SOAP 1.2 XML
        StringBuilder sb = new StringBuilder();
        sb.append("<?xml version=\"1.0\" encoding=\"utf-8\"?>\n");
        sb.append("<soap12:Envelope")
                .append(" xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\"")
                .append(" xmlns:xsd=\"http://www.w3.org/2001/XMLSchema\"")
                .append(" xmlns:soap12=\"http://www.w3.org/2003/05/soap-envelope\">\n");
        sb.append("  <soap12:Body>\n");
        sb.append("    <").append(opName).append(" xmlns=\"").append(targetNs).append("\">\n");
        if (params != null) {
            for (Map<String, String> p : params) {
                sb.append("      <").append(p.get("name")).append(">")
                        .append(values.get(p.get("name")))
                        .append("</").append(p.get("name")).append(">\n");
            }
        }
        sb.append("    </").append(opName).append(">\n");
        sb.append("  </soap12:Body>\n");
        sb.append("</soap12:Envelope>");

        String xml = sb.toString();
        String contentType = "application/soap+xml; charset=utf-8";
        if (soapAction != null && !soapAction.isEmpty()) {
            contentType += "; action=\"" + soapAction + "\"";
        }

        System.out.println("--- SOAP 1.2 请求 ---");
        System.out.println("POST " + endpoint);
        System.out.println("Content-Type: " + contentType);
        System.out.println(xml);

        HttpResponse resp = HttpRequest.post(endpoint)
                .header("Content-Type", contentType)
                .body(xml)
                .timeout(30000)
                .execute();

        System.out.println("\n--- SOAP 1.2 响应 (HTTP " + resp.getStatus() + ") ---");
        String body = resp.body();
        System.out.println(body);
        return body;
    }

    /**
     * HTTP GET 调用方式
     *
     * @param endpoint 服务端点地址
     * @param op 操作信息,包含name、httpLocation、inputParams
     * @param values 参数值Map,key为参数名,value为参数值
     * @return HTTP响应字符串
     */
    @SuppressWarnings("unchecked")
    static String callHttpGet(String endpoint, Map<String, Object> op, Map<String, String> values) {
        String httpLocation = (String) op.get("httpLocation");
        List<Map<String, String>> params =
                (List<Map<String, String>>) op.get("inputParams");

        // 拼URL参数
        StringBuilder urlSb = new StringBuilder();
        urlSb.append(endpoint);
        if (httpLocation != null) urlSb.append(httpLocation);

        if (params != null && !params.isEmpty()) {
            urlSb.append("?");
            for (int i = 0; i < params.size(); i++) {
                if (i > 0) urlSb.append("&");
                String name = params.get(i).get("name");
                String value = values.get(name);
                urlSb.append(encode(name)).append("=").append(encode(value));
            }
        }

        String url = urlSb.toString();
        System.out.println("--- HTTP GET 请求 ---");
        System.out.println("GET " + url);

        HttpResponse resp = HttpRequest.get(url)
                .timeout(30000)
                .execute();

        System.out.println("\n--- HTTP GET 响应 (HTTP " + resp.getStatus() + ") ---");
        String body = resp.body();
        System.out.println(body);
        return body;
    }

    /**
     * HTTP POST 调用方式
     *
     * @param endpoint 服务端点地址
     * @param op 操作信息,包含name、httpLocation、inputParams
     * @param values 参数值Map,key为参数名,value为参数值
     * @return HTTP响应字符串
     */
    @SuppressWarnings("unchecked")
    static String callHttpPost(String endpoint, Map<String, Object> op, Map<String, String> values) {
        String httpLocation = (String) op.get("httpLocation");
        List<Map<String, String>> params =
                (List<Map<String, String>>) op.get("inputParams");

        // 拼表单参数
        StringBuilder formSb = new StringBuilder();
        if (params != null) {
            for (int i = 0; i < params.size(); i++) {
                if (i > 0) formSb.append("&");
                String name = params.get(i).get("name");
                String value = values.get(name);
                formSb.append(encode(name)).append("=").append(encode(value));
            }
        }

        String url = endpoint;
        if (httpLocation != null) url += httpLocation;
        String formBody = formSb.toString();

        System.out.println("--- HTTP POST 请求 ---");
        System.out.println("POST " + url);
        System.out.println("Content-Type: application/x-www-form-urlencoded");
        System.out.println(formBody);

        HttpResponse resp = HttpRequest.post(url)
                .header("Content-Type", "application/x-www-form-urlencoded")
                .body(formBody)
                .timeout(30000)
                .execute();

        System.out.println("\n--- HTTP POST 响应 (HTTP " + resp.getStatus() + ") ---");
        String body = resp.body();
        System.out.println(body);
        return body;
    }

    // ==================== 响应解析（兼容SOAP和纯XML） ====================

    /**
     * 解析响应数据,兼容SOAP和纯XML格式
     *
     * @param xml 响应XML字符串
     * @return 解析后的数据列表
     * @throws Exception 解析异常
     */
    static List<Map<String, Object>> parseResponse(String xml) throws Exception {
        SAXReader reader = new SAXReader();
        Document doc = reader.read(
                new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8)));
        Element root = doc.getRootElement();

        // 判断是SOAP信封还是纯XML
        if (isSoapEnvelope(root)) {
            return parseSoapBody(root);
        } else {
            return parsePlainXml(root);
        }
    }

    /**
     * 判断是否是SOAP信封
     *
     * @param root XML根元素
     * @return true表示是SOAP信封,false表示是纯XML
     */
    static boolean isSoapEnvelope(Element root) {
        String ns = root.getNamespaceURI();
        return ns != null && (ns.contains("soap-envelope") || ns.contains("soap/envelope"));
    }

    /**
     * 解析SOAP信封中的Body部分
     *
     * @param root SOAP信封根元素
     * @return 解析后的数据列表,如果存在Fault则包含错误信息
     */
    static List<Map<String, Object>> parseSoapBody(Element root) {
        List<Map<String, Object>> result = new ArrayList<>();
        Element body = childByLocal(root, "Body");
        if (body == null) return result;

        // 检查Fault
        Element fault = childByLocal(body, "Fault");
        if (fault != null) {
            Map<String, Object> fm = new LinkedHashMap<>();
            fm.put("_isFault", true);
            for (Object childObj : fault.elements()) {
                Element child = (Element) childObj;
                fm.put(child.getName(), child.getTextTrim());
            }
            result.add(fm);
            return result;
        }

        Element respElem = firstChild(body);
        if (respElem == null) return result;
        Element resultElem = firstChild(respElem);
        if (resultElem == null) return result;

        return extractData(resultElem);
    }

    /**
     * 解析纯XML(HTTP GET/POST 的响应)
     *
     * @param root XML根元素
     * @return 解析后的数据列表
     */
    static List<Map<String, Object>> parsePlainXml(Element root) {
        return extractData(root);
    }

    /**
     * 通用数据提取:处理数组和结构体
     *
     * @param container 容器元素
     * @return 提取的数据列表
     */
    static List<Map<String, Object>> extractData(Element container) {
        List<Map<String, Object>> result = new ArrayList<>();
        List<Element> children = childElements(container);

        if (children.isEmpty()) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put(container.getName(), container.getTextTrim());
            result.add(row);
        } else if (isUniformTag(children)) {
            // 数组: 同名子元素 → 每个一条记录
            for (Element c : children) {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put(c.getName(), c.getTextTrim());
                result.add(row);
            }
        } else {
            // 结构体: 不同名子元素 → 一条记录
            Map<String, Object> row = new LinkedHashMap<>();
            for (Element c : children) {
                List<Element> gc = childElements(c);
                if (gc.isEmpty()) {
                    row.put(c.getName(), c.getTextTrim());
                } else {
                    // 嵌套数组
                    List<String> vals = new ArrayList<>();
                    for (Element g : gc) vals.add(g.getTextTrim());
                    row.put(c.getName(), vals);
                }
            }
            result.add(row);
        }
        return result;
    }

    // ==================== 工具方法 ====================

    /**
     * 获取本地名称,去除命名空间前缀
     *
     * @param qname 限定名称 (如 tns:getUser)
     * @return 本地名称 (如 getUser)
     */
    static String localName(String qname) {
        if (qname == null) return "";
        int i = qname.indexOf(':');
        return i >= 0 ? qname.substring(i + 1) : qname;
    }

    /**
     * 根据本地名称查找子元素
     *
     * @param parent 父元素
     * @param name 子元素名称
     * @return 找到的子元素,未找到返回null
     */
    static Element childByLocal(Element parent, String name) {
        for (Object obj : parent.elements()) {
            Element child = (Element) obj;
            if (name.equals(child.getName())) return child;
        }
        return null;
    }

    /**
     * 递归查找指定名称的子元素
     *
     * @param parent 父元素
     * @param name 要查找的元素名称
     * @return 找到的元素,未找到返回null
     */
    static Element findDeepByLocal(Element parent, String name) {
        Element found = childByLocal(parent, name);
        if (found != null) return found;
        for (Object obj : parent.elements()) {
            found = findDeepByLocal((Element) obj, name);
            if (found != null) return found;
        }
        return null;
    }

    /**
     * 获取第一个子元素
     *
     * @param parent 父元素
     * @return 第一个子元素,没有子元素返回null
     */
    static Element firstChild(Element parent) {
        for (Object obj : parent.elements()) return (Element) obj;
        return null;
    }

    /**
     * 获取所有子元素列表
     *
     * @param parent 父元素
     * @return 子元素列表
     */
    static List<Element> childElements(Element parent) {
        List<Element> list = new ArrayList<>();
        for (Object obj : parent.elements()) list.add((Element) obj);
        return list;
    }

    /**
     * 判断子元素是否具有统一的标签名
     *
     * @param elems 子元素列表
     * @return true表示所有子元素标签名相同,false表示不同
     */
    static boolean isUniformTag(List<Element> elems) {
        if (elems.size() <= 1) return true;
        String first = elems.get(0).getName();
        for (int i = 1; i < elems.size(); i++) {
            if (!elems.get(i).getName().equals(first)) return false;
        }
        return true;
    }

    /**
     * URL编码
     *
     * @param s 待编码的字符串
     * @return 编码后的字符串
     */
    static String encode(String s) {
        try {
            return URLEncoder.encode(s, "UTF-8");
        } catch (Exception e) {
            return s;
        }
    }
}

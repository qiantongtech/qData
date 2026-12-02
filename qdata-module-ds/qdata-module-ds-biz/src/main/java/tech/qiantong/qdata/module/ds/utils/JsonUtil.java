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

package tech.qiantong.qdata.module.ds.utils;


import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import tech.qiantong.qdata.common.utils.JSONUtils;
import tech.qiantong.qdata.module.ds.dal.dataobject.api.DsApiDO;
import tech.qiantong.qdata.module.ds.dal.dataobject.dto.ResParam;

import java.util.*;
import java.util.stream.Collectors;

/**
 * JSON conversion utility.
 * @author chen
 */
public class JsonUtil {

    public static final String TYPE_long = "long";
    public static final String TYPE_double = "double";
    public static final String TYPE_Boolean = "Boolean";
    public static final String TYPE_String = "String";
    public static final String TYPE_Data = "Data";
    public static final String TYPE_Object = "Object";
    public static final String TYPE_Array = "Array";
    public static final String TYPE_ArrayList = "ArrayList";

    /**
     * Converts a JSON string to a map.
     *
     * @param jsonString
     * @return map
     */
    public static Map<String,Object> parseJsonToMap(String jsonString) {
        Map<String,Object> map = JSON.parseObject(jsonString, Map.class);
        System.err.println("JSON to Map:");
        for (Object obj : map.keySet()) {
            System.err.print(obj + "-" + map.get(obj));
        }
        System.err.println();
        return map;
    }

    /**
     * Converts a JSON string to List<Map<String, Object>>.
     *
     * @param jsonString JSON string
     * @return the converted List<Map<String, Object>>
     */
    public static List<Object>  parseJsonToListMap(String jsonString) {
        List<Object> list = JSON.parseObject(jsonString, new TypeReference<List<Object>>(){});
        System.err.println("JSON to List<Map>:");
        System.err.println("jsonString");
        return list;
    }

    /**
     * Converts a map to JSON.
     *
     * @param map
     * @return
     */
    public static String parseMapToJson(Map<String, Object> map) {
        String json = JSON.toJSONString(map);
        System.err.println("Map to JSON:");
        System.err.println(json);
        return json;
    }

    /**
     * Converts an object to JSON.
     *
     * @param map
     * @return
     */
    public static String parseObjectToJson(Object map) {
        String json = JSON.toJSONString(map);
        System.err.println("Map to JSON:");
        System.err.println(json);
        return json;
    }



    /**
     * Packages and filters parameters.
     *
     * @param jsonToMap
     * @param api
     * @return
     */
    public static Map<String, Object> packFilterParameterOrMap(Map<String, Object> jsonToMap, DsApiDO api) {
        //Create response parameters.
        Map<String,Object> parameter = new HashMap<>();

        try {
            //Get the configured response information.
            List<ResParam> resParams = api.getResParamsList();
            //Iterate through the values.
            for (ResParam resParam : resParams) {
                //Field name
                String fieldName = resParam.getFieldName();
                if(StringUtils.isBlank(fieldName)){
                    continue;
                }
                //Get information.
                Object object = MapUtils.getObject(jsonToMap, fieldName, null);
                //Build parameters.
                JsonUtil.recursionPackFilterParameter(resParam, object,parameter);
            }
            //Return the result.
            return parameter;
        }catch (Exception e){
            return jsonToMap;
        }

    }

    /**
     * Stores information recursively.
     * @param object
     * @param parameter
     * @return
     */
    public static void recursionPackFilterParameter(ResParam resParam, Object object, Map<String, Object> parameter) {
        String dataType = resParam.getDataType();
        //Field name
        String fieldName = resParam.getFieldName();
        if(object == null){
            parameter.put(fieldName,object);
            return;
        }
        //Primitive type.
        if(StringUtils.equals( TYPE_long ,dataType)
            || StringUtils.equals( TYPE_double ,dataType)
            || StringUtils.equals( TYPE_Boolean ,dataType)
            || StringUtils.equals( TYPE_String ,dataType)
            || StringUtils.equals( TYPE_Data ,dataType)
            || StringUtils.equals( TYPE_Array ,dataType) ){
            parameter.put(fieldName,object);
            return;
        }
        //map
        if(StringUtils.equals( TYPE_Object ,dataType)) {
            recursionPackFilterMap(resParam,object,parameter);
            return;
        }
        //list
        if(StringUtils.equals( TYPE_ArrayList ,dataType)) {
            List<Map> objects = new ArrayList<>();
            recursionPackFilterList(resParam,object,objects);
            parameter.put(fieldName,objects);
            return;
        }
        //Default handling.
        parameter.put(fieldName,object);
    }

    /**
     * Stores information recursively.
     *  Map
     * @param object
     * @param parameter
     * @return
     */
    public static void recursionPackFilterMap(ResParam resParam, Object object, Map<String, Object> parameter) {
        //Field name
        String fieldName = resParam.getFieldName();
        Map<Object, Object> objectmap = (Map<Object, Object>) object;
        if(MapUtils.isEmpty(objectmap)){
            parameter.put(fieldName,object);
        }

        List<ResParam> resParamList = resParam.getResParamList();

        Map<String, Object> paramMap = new HashMap<>();
        for (ResParam param : resParamList) {
            //Field name
            String paramName = param.getFieldName();
            if(StringUtils.isBlank(paramName)){
                continue;
            }
            //Get information.
            Object objectparam = MapUtils.getObject(objectmap, paramName, null);
            recursionPackFilterParameter(param,objectparam,paramMap);
        }
        parameter.put(fieldName,paramMap);
    }

    /**
     * Stores information recursively.
     *  list
     * @param o
     * @param parameter
     * @return
     */
    public static void recursionPackFilterList(ResParam resParam, Object o, List<Map>  parameter) {
        List<Map> objectList = (List<Map>) o;

        // Get the fields to return.
        List<ResParam> resParamList = resParam.getResParamList();
        for (Map map : objectList) {
            //Create response parameters.
            Map<String,Object> param = new HashMap<>();
            for (ResParam resMap : resParamList) {
                recursionPackFilterMap(resMap,map,param);
            }

            parameter.add(param);

        }
    }

    public static Map<String, Object> buildRequestObject(DsApiDO api,Map<String, Object> params) {
        String headerJson = api.getHeaderJson();
        Map<String, Object> result = new HashMap<>();
        if(StringUtils.isNotEmpty(headerJson)){
            List<Map<String, Object>> maps = JSONUtils.convertTaskDefinitionJson(headerJson);
            List<Map<String, String>> fieldHerderList = maps.stream()
                    .map(m -> {
                        Map<String, String> header = new HashMap<>(2);
                        header.put("name",       Objects.toString(m.get("name"), ""));
                        header.put("defaultValue", Objects.toString(m.get("defaultValue"), ""));
                        return header;
                    })
                    .collect(Collectors.toList());
            result.put("fieldHerderList", fieldHerderList);
        }
        result.put("params", params);
        return result;
    }

}

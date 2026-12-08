package com.vat.system.service;

import java.util.List;

public final class PermCatalog {

    public record Item(String code, String name) {
    }

    public record Group(String group, List<Item> items) {
    }

    public static final List<Group> GROUPS = List.of(
            new Group("工作台", List.of(
                    new Item("vat:dashboard:view", "查看工作台"))),
            new Group("销项管理", List.of(
                    new Item("vat:output:list", "保单与销项列表"),
                    new Item("vat:output:add", "新增保单"),
                    new Item("vat:output:invoice", "开具发票"),
                    new Item("vat:output:red", "红冲发票"))),
            new Group("进项管理", List.of(
                    new Item("vat:input:list", "进项发票列表"),
                    new Item("vat:input:add", "新增进项发票"),
                    new Item("vat:input:verify", "发票查验"),
                    new Item("vat:input:certify", "勾选认证"),
                    new Item("vat:transfer:list", "进项转出列表"),
                    new Item("vat:transfer:manual", "手工转出"),
                    new Item("vat:transfer:import", "模拟外部推送"))),
            new Group("申报管理", List.of(
                    new Item("vat:filing:list", "申报台账"),
                    new Item("vat:filing:generate", "生成申报表"),
                    new Item("vat:filing:submit", "提交申报"),
                    new Item("vat:filing:pay", "申报缴款"))),
            new Group("对账与通道", List.of(
                    new Item("vat:recon:view", "对账中心"),
                    new Item("vat:taxbureau:view", "税局通道"))),
            new Group("数据接入与批处理", List.of(
                    new Item("vat:source:list", "源事件列表"),
                    new Item("vat:source:import", "导入源事件"),
                    new Item("vat:source:transform", "转换源事件"),
                    new Item("vat:batch:list", "批处理作业列表"),
                    new Item("vat:batch:run", "运行批处理作业"))),
            new Group("基础配置", List.of(
                    new Item("vat:config:list", "查看配置"),
                    new Item("vat:config:edit", "维护配置"))),
            new Group("系统管理", List.of(
                    new Item("system:user:list", "用户列表"),
                    new Item("system:user:add", "新增用户"),
                    new Item("system:user:edit", "编辑用户"),
                    new Item("system:user:delete", "删除用户"),
                    new Item("system:user:reset", "重置密码"),
                    new Item("system:role:list", "角色列表"),
                    new Item("system:role:add", "新增角色"),
                    new Item("system:role:edit", "编辑角色"),
                    new Item("system:role:delete", "删除角色")))
    );

    private PermCatalog() {
    }

    public static List<String> allCodes() {
        return GROUPS.stream()
                .flatMap(g -> g.items().stream())
                .map(Item::code)
                .toList();
    }

    public static List<String> vatCodes() {
        return allCodes().stream().filter(c -> c.startsWith("vat:")).toList();
    }
}
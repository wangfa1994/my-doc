# 003-restructure-mvc

后端各模块内按五层组织（controller/service/dto/dao/entity），配置类统一放 config 包，新增 util 工具包与统一响应格式 Result(code/message/data)，并写入项目规则供后续变更遵循

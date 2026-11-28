/**
 * 网关模块：第一版承载 API 路由与跨域配置，微服务阶段演进为 doc-gateway。
 * 采用模块优先结构：controller/service/dto/dao/entity 为模块内五层，config 只放网关专属配置（如 SecurityConfig）。
 * 跨模块只通过接口与本模块 dto 交互，不共享 entity；全局配置在 com.mydoc.config。
 */
package com.mydoc.gateway;

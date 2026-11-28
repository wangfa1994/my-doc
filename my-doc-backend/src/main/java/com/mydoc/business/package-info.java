/**
 * 业务模块：知识库核心业务，未来演进为 doc-business 服务。
 * 采用模块优先结构：controller/service/dto/dao/entity 为模块内五层，config 只放模块专属配置。
 * 跨模块只通过接口与本模块 dto 交互，不共享 entity；全局配置在 com.mydoc.config。
 */
package com.mydoc.business;

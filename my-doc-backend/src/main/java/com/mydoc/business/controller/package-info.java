/**
 * 业务模块控制层：接收并校验 HTTP 请求，调用本模块 service，业务响应统一使用 Result。
 * 本层不承载业务规则，也不直接访问 dao 或 entity。
 */
package com.mydoc.business.controller;

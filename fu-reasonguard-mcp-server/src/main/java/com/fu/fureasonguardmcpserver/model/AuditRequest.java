package com.fu.fureasonguardmcpserver.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
/**
 * 审核请求类
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AuditRequest {
    private String content;
}

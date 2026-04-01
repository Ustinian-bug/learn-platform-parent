package com.mzstarter.common.constant;

/**
 * 通用常量
 */
public class CommonConstant {
    // Header常量
    public static final String TOKEN = "token";
    public static final String AUTHORIZATION = "Authorization";
    public static final String BEARER = "Bearer ";
    public static final String USER_ID = "userId";
    public static final String FROM = "from";
    public static final String FEIGN = "feign";
    
    // 用户角色
    public static final int ROLE_ADMIN = 1;
    public static final int ROLE_USER = 2;
    public static final int ROLE_VIP = 3;
    
    // 状态
    public static final int STATUS_DISABLED = 0;
    public static final int STATUS_ENABLED = 1;
    
    // 知识库状态
    public static final int KNOWLEDGE_DRAFT = 0;
    public static final int KNOWLEDGE_PUBLISHED = 1;
    public static final int KNOWLEDGE_OFFLINE = 2;
    
    // 题目类型
    public static final int QUESTION_SINGLE = 1;
    public static final int QUESTION_MULTIPLE = 2;
    public static final int QUESTION_JUDGE = 3;
    public static final int QUESTION_PROGRAMMING = 4;
    
    // 难度
    public static final int DIFFICULTY_EASY = 1;
    public static final int DIFFICULTY_MEDIUM = 2;
    public static final int DIFFICULTY_HARD = 3;
    
    // 默认密码
    public static final String DEFAULT_PASSWORD = "123456";
}
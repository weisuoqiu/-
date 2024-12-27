/**
 * @projectName springAi
 * @package com.example.springai.model
 * @className com.example.springai.model.Judge
 * @copyright Copyright 2024 Thunisoft, Inc All rights reserved.
 */
package com.example.springai.model;


import java.util.Date;

import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

@Data
@TableName("judge")
public class Judge {
    private String id;
    private String content;
    private int judge;
    private Date time;
    private String userId;
    private String answer;
    private String username;

}
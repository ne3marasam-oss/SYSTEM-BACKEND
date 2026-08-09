package com.sch.sasing.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class ViewController {

    @RequestMapping({"/", "/expense", "/reports"})
    public String index() {
        // يقوم بتوجيه كافة هذه المسارات إلى ملف index.html
        // (نمط شائع في تطبيقات Single Page Application مثل React أو Angular)
        return "index.html";
    }
}
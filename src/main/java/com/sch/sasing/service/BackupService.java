package com.sch.sasing.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;

@Service
public class BackupService {

    // دالة إنشاء النسخة (تأكد أنها بدون وسائط)
    public String createBackup() throws IOException, InterruptedException {
        // منطق إنشاء نسخة SQL هنا
        return "C:/backups/backup.sql"; 
    }

    // الدالة المفقودة التي سببت الخطأ في Controller سطر 47
    public void restoreBackup(MultipartFile file) throws Exception {
        // منطق استعادة البيانات من الملف المرفوع
        if (file.isEmpty()) throw new Exception("File is empty");
        // تنفيذ أوامر mysql restore هنا
    }
}
# اختيار بيئة جافا
FROM openjdk:17-jdk-slim
# نسخ ملف الجار الخاص بك إلى الحاوية
COPY target/*.jar app.jar
# أمر تشغيل التطبيق
ENTRYPOINT ["java", "-jar", "/app.jar"]
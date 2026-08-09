# اختيار بيئة جافا
FROM eclipse-temurin:17-jdk-jammy
# نسخ ملف الجار الخاص بك إلى الحاوية
COPY target/*.jar app.jar
# أمر تشغيل التطبيق
ENTRYPOINT ["java", "-jar", "/app.jar"]
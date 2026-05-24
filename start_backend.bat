@echo off

set BASE_DIR=C:\Users\zxy\Desktop\java实验2\java zuoye2
set CLASSES_DIR=%BASE_DIR%\backend\target\classes
set MAVEN_REPO=C:\Users\zxy\.m2\repository

set CLASSPATH=%CLASSES_DIR%

rem Spring Boot dependencies
set CLASSPATH=%CLASSPATH%;%MAVEN_REPO%\org\springframework\boot\spring-boot\2.7.18\spring-boot-2.7.18.jar
set CLASSPATH=%CLASSPATH%;%MAVEN_REPO%\org\springframework\boot\spring-boot-autoconfigure\2.7.18\spring-boot-autoconfigure-2.7.18.jar
set CLASSPATH=%CLASSPATH%;%MAVEN_REPO%\org\springframework\boot\spring-boot-starter-web\2.7.18\spring-boot-starter-web-2.7.18.jar
set CLASSPATH=%CLASSPATH%;%MAVEN_REPO%\org\springframework\boot\spring-boot-starter\2.7.18\spring-boot-starter-2.7.18.jar
set CLASSPATH=%CLASSPATH%;%MAVEN_REPO%\org\springframework\boot\spring-boot-starter-validation\2.7.18\spring-boot-starter-validation-2.7.18.jar
set CLASSPATH=%CLASSPATH%;%MAVEN_REPO%\org\springframework\boot\spring-boot-starter-websocket\2.7.18\spring-boot-starter-websocket-2.7.18.jar

rem Spring dependencies
set CLASSPATH=%CLASSPATH%;%MAVEN_REPO%\org\springframework\spring-core\5.3.29\spring-core-5.3.29.jar
set CLASSPATH=%CLASSPATH%;%MAVEN_REPO%\org\springframework\spring-context\5.3.29\spring-context-5.3.29.jar
set CLASSPATH=%CLASSPATH%;%MAVEN_REPO%\org\springframework\spring-web\5.3.29\spring-web-5.3.29.jar
set CLASSPATH=%CLASSPATH%;%MAVEN_REPO%\org\springframework\spring-webmvc\5.3.29\spring-webmvc-5.3.29.jar
set CLASSPATH=%CLASSPATH%;%MAVEN_REPO%\org\springframework\spring-beans\5.3.29\spring-beans-5.3.29.jar
set CLASSPATH=%CLASSPATH%;%MAVEN_REPO%\org\springframework\spring-expression\5.3.29\spring-expression-5.3.29.jar
set CLASSPATH=%CLASSPATH%;%MAVEN_REPO%\org\springframework\spring-jcl\5.3.29\spring-jcl-5.3.29.jar

rem MyBatis Plus
set CLASSPATH=%CLASSPATH%;%MAVEN_REPO%\com\baomidou\mybatis-plus-boot-starter\3.5.3.1\mybatis-plus-boot-starter-3.5.3.1.jar
set CLASSPATH=%CLASSPATH%;%MAVEN_REPO%\com\baomidou\mybatis-plus\3.5.3.1\mybatis-plus-3.5.3.1.jar
set CLASSPATH=%CLASSPATH%;%MAVEN_REPO%\org\mybatis\mybatis\3.5.11\mybatis-3.5.11.jar

rem Database
set CLASSPATH=%CLASSPATH%;%MAVEN_REPO%\com\h2database\h2\2.2.224\h2-2.2.224.jar

rem JWT
set CLASSPATH=%CLASSPATH%;%MAVEN_REPO%\io\jsonwebtoken\jjwt\0.9.1\jjwt-0.9.1.jar
set CLASSPATH=%CLASSPATH%;%MAVEN_REPO%\javax\xml\bind\jaxb-api\2.3.1\jaxb-api-2.3.1.jar

rem BCrypt
set CLASSPATH=%CLASSPATH%;%MAVEN_REPO%\org\mindrot\jbcrypt\0.4\jbcrypt-0.4.jar

rem FastJSON
set CLASSPATH=%CLASSPATH%;%MAVEN_REPO%\com\alibaba\fastjson\1.2.83\fastjson-1.2.83.jar

rem Commons IO
set CLASSPATH=%CLASSPATH%;%MAVEN_REPO%\commons-io\commons-io\2.11.0\commons-io-2.11.0.jar

rem Jackson
set CLASSPATH=%CLASSPATH%;%MAVEN_REPO%\com\fasterxml\jackson\core\jackson-databind\2.13.5\jackson-databind-2.13.5.jar
set CLASSPATH=%CLASSPATH%;%MAVEN_REPO%\com\fasterxml\jackson\core\jackson-core\2.13.5\jackson-core-2.13.5.jar
set CLASSPATH=%CLASSPATH%;%MAVEN_REPO%\com\fasterxml\jackson\core\jackson-annotations\2.13.5\jackson-annotations-2.13.5.jar

rem Validation
set CLASSPATH=%CLASSPATH%;%MAVEN_REPO%\jakarta\validation\jakarta.validation-api\2.0.2\jakarta.validation-api-2.0.2.jar
set CLASSPATH=%CLASSPATH%;%MAVEN_REPO%\org\hibernate\validator\hibernate-validator\6.2.5.Final\hibernate-validator-6.2.5.Final.jar

rem Lombok
set CLASSPATH=%CLASSPATH%;%MAVEN_REPO%\org\projectlombok\lombok\1.18.30\lombok-1.18.30.jar

rem Tomcat
set CLASSPATH=%CLASSPATH%;%MAVEN_REPO%\org\apache\tomcat\embed\tomcat-embed-core\9.0.80\tomcat-embed-core-9.0.80.jar
set CLASSPATH=%CLASSPATH%;%MAVEN_REPO%\org\apache\tomcat\embed\tomcat-embed-el\9.0.80\tomcat-embed-el-9.0.80.jar
set CLASSPATH=%CLASSPATH%;%MAVEN_REPO%\org\apache\tomcat\embed\tomcat-embed-websocket\9.0.80\tomcat-embed-websocket-9.0.80.jar

echo Starting backend server...
java -cp "%CLASSPATH%" com.social.post.SocialPostApplication
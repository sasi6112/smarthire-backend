@echo off
SET MAVEN_PROJECTBASEDIR=%~dp0
SET WRAPPER_JAR=%MAVEN_PROJECTBASEDIR%.mvn\wrapper\maven-wrapper.jar
FOR /f "tokens=*" %%i IN ('where java') DO SET JAVA_EXEC=%%i
%JAVA_EXEC% -cp %WRAPPER_JAR% org.apache.maven.wrapper.MavenWrapperMain %*

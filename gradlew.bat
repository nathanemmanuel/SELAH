@echo off
if defined JAVA_HOME goto java_found
set "JAVA_HOME=C:\Users\ThinkPad T470\.antigravity\extensions\redhat.java-1.54.0-win32-x64\jre\21.0.10-win32-x86_64"
:java_found
"%JAVA_HOME%\bin\java.exe" -classpath "gradle\wrapper\gradle-wrapper.jar" org.gradle.wrapper.GradleWrapperMain %*

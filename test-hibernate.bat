@echo off
REM ============================================================
REM Script de Test Hibernate - Parking Management System
REM ============================================================

echo.
echo ============================================================
echo   TEST HIBERNATE ORM - Parking Application
echo ============================================================
echo.

REM Définir les chemins
set PROJECT_DIR=C:\Users\lenovo\Desktop\ProjetJAVAAVANCE\parking
set M2_REPO=%USERPROFILE%\.m2\repository
set MYSQL_JAR=%M2_REPO%\com\mysql\mysql-connector-j\8.3.0\mysql-connector-j-8.3.0.jar
set HIBERNATE_CORE=%M2_REPO%\org\hibernate\hibernate-core\5.6.15.Final\hibernate-core-5.6.15.Final.jar
set HIBERNATE_COMMON=%M2_REPO%\org\hibernate\common\hibernate-commons-annotations\5.1.2.Final\hibernate-commons-annotations-5.1.2.Final.jar
set JPA_API=%M2_REPO%\javax\persistence\javax.persistence-api\2.2\javax.persistence-api-2.2.jar
set JBOSS_LOGGING=%M2_REPO%\org\jboss\logging\jboss-logging\3.4.3.Final\jboss-logging-3.4.3.Final.jar
set JAVASSIST=%M2_REPO%\org\javassist\javassist\3.27.0-GA\javassist-3.27.0-GA.jar
set BYTE_BUDDY=%M2_REPO%\net\bytebuddy\byte-buddy\1.12.9\byte-buddy-1.12.9.jar
set ANTLR=%M2_REPO%\org\antlr\antlr4-runtime\4.9.1\antlr4-runtime-4.9.1.jar
set JANDEX=%M2_REPO%\org\jboss\jandex\2.4.2.Final\jandex-2.4.2.Final.jar
set CLASSMATE=%M2_REPO%\com\fasterxml\classmate\1.5.1\classmate-1.5.1.jar
set ACTIVATION=%M2_REPO%\javax\activation\javax.activation-api\1.2.0\javax.activation-api-1.2.0.jar
set JAXB_API=%M2_REPO%\javax\xml\bind\jaxb-api\2.3.1\jaxb-api-2.3.1.jar
set JAXB_RUNTIME=%M2_REPO%\org\glassfish\jaxb\jaxb-runtime\2.3.1\jaxb-runtime-2.3.1.jar

echo [1/3] Compilation du projet...
cd /d %PROJECT_DIR%
call mvn clean compile -q
if errorlevel 1 (
    echo ❌ ERREUR: Compilation échouée
    pause
    exit /b 1
)
echo ✅ Compilation réussie
echo.

echo [2/3] Construction du classpath Hibernate...
set CP=%PROJECT_DIR%\target\classes
set CP=%CP%;%MYSQL_JAR%
set CP=%CP%;%HIBERNATE_CORE%
set CP=%CP%;%HIBERNATE_COMMON%
set CP=%CP%;%JPA_API%
set CP=%CP%;%JBOSS_LOGGING%
set CP=%CP%;%JAVASSIST%
set CP=%CP%;%BYTE_BUDDY%
set CP=%CP%;%ANTLR%
set CP=%CP%;%JANDEX%
set CP=%CP%;%CLASSMATE%
set CP=%CP%;%ACTIVATION%
set CP=%CP%;%JAXB_API%
set CP=%CP%;%JAXB_RUNTIME%
echo ✅ Classpath configuré
echo.

echo [3/3] Exécution de HibernateDemo...
echo ============================================================
java -cp "%CP%" com.examen.parking.demo.HibernateDemo
echo ============================================================
echo.

if errorlevel 1 (
    echo ❌ ERREUR lors de l'exécution
) else (
    echo ✅ Test Hibernate terminé avec succès!
)

echo.
pause

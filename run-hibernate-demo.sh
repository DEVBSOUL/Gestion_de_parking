#!/bin/bash
# Test Hibernate Demo - Simple Version

cd "C:\Users\lenovo\Desktop\ProjetJAVAAVANCE\parking"

echo "Compilation..."
mvn clean compile -q

echo ""
echo "Exécution HibernateDemo..."
mvn exec:java -Dexec.mainClass=com.examen.parking.demo.HibernateDemo -q

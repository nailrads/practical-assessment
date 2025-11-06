FROM tomcat:10.0-jdk17 AS production

COPY ./target/org-data-export-service.war /usr/local/tomcat/webapps

EXPOSE 8080
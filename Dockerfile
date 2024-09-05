FROM registry.xdp.vn:5000/openjdk:19-jdk-alpine
LABEL maintainer="ducta286@gmail.com"
COPY build/libs/*.jar /ngs/
COPY build/resources/main/* /ngs/config/

ENTRYPOINT ["java","-Djava.security.egd=file:/dev/./urandom","-jar","/ngs/service-3.0.0.jar"]

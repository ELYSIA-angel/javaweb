FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY .mvn .mvn
COPY mvnw mvnw
COPY mvnw.cmd mvnw.cmd
COPY docker-settings.xml docker-settings.xml
COPY src src
# 使用阿里云 Maven 镜像加速构建，跳过测试
RUN chmod +x mvnw && ./mvnw -q -B -s docker-settings.xml -DskipTests package

FROM eclipse-temurin:21-jre-alpine
RUN addgroup -S app && adduser -S app -G app
WORKDIR /app
# 文件上传目录（compose 中通过 uploads 数据卷持久化）
RUN mkdir -p /app/uploads && chown -R app:app /app
COPY --from=build /app/target/*.jar app.jar
USER app
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]

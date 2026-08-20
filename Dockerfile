FROM eclipse-temurin:25
LABEL maintainer="https://github.com/MthsMotta"
WORKDIR /tarefa
COPY /target/tarefas-0.0.1-SNAPSHOT.jar /tarefa/tarefas-backend.jar
ENTRYPOINT ["java", "-jar", "tarefas-backend.jar"]
FROM ubuntu:20.04

ARG maven_repo=maven-snapshots
ARG ldram_renderagent_version=1.0-SNAPSHOT

RUN apt-get update && \
    apt-get install -y povray \
    curl \
    unzip \
    wget \
    java-common

# Install Java
RUN wget -O /amazon-corretto-17-x64-linux-jdk.deb https://corretto.aws/downloads/latest/amazon-corretto-17-x64-linux-jdk.deb && \
    dpkg --install /amazon-corretto-17-x64-linux-jdk.deb

ENV JAVA_HOME=/usr/lib/jvm/default-jvm
ENV PATH=$PATH:/usr/lib/jvm/default-jvm/bin

# Install LDRAW parts
RUN mkdir /ldraw && \
    wget -O /ldraw/complete.zip https://www.ldraw.org/library/updates/complete.zip && \
    unzip /ldraw/complete.zip -d / && \
    rm /ldraw/complete.zip

# Set the LDRAWDIR environment variable
ENV LDRAWDIR /ldraw

# Create a directory for ldram (L4P runs in-process; native l3p binary is no longer required)
RUN mkdir /ldram

# Create a working directory for pov
RUN mkdir /ldram-pov

# Hack to not cache the layer from this point
ARG BUILDDATE=unknown
RUN echo ${BUILDDATE} > /skipcache

# Copy the application.properties
COPY application.properties /ldram

# Download the LDRAM Rendering Agent jar
RUN curl -L -X GET "http://nexus.delawarebay/service/rest/v1/search/assets/download?sort=version&repository=$maven_repo&maven.groupId=org.ldram&maven.artifactId=ldram-renderingagent-standalone&maven.baseVersion=$ldram_renderagent_version&maven.extension=jar" -H "accept: application/json" -o /ldram/LDRAMRenderer.jar

# Uninstall utilities
RUN apt-get --purge remove -y curl unzip wget

# Remove the hack skipcache file
RUN rm /skipcache

ENTRYPOINT ["java", "-Dapplication.properties.location=/ldram/application.properties", "-jar", "/ldram/LDRAMRenderer.jar"]

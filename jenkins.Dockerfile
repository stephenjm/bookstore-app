FROM jenkins/jenkins:lts

USER root

# Install Docker CLI using static binary (avoids SSL certificate issues)
RUN curl -fsSLO https://download.docker.com/linux/static/stable/x86_64/docker-27.0.3.tgz \
    && tar xzvf docker-27.0.3.tgz --strip 1 -C /usr/local/bin docker/docker \
    && rm docker-27.0.3.tgz

# Install additional tools
RUN apt-get update && \
    apt-get install -y vim git && \
    apt-get clean && \
    rm -rf /var/lib/apt/lists/*

USER jenkins

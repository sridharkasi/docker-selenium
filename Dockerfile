FROM maven:3.9-eclipse-temurin-17

# Headless Chrome; Selenium Manager (bundled in selenium-java 4.6+) auto-downloads
# a matching chromedriver at runtime, so no separate driver install is needed here.
RUN apt-get update \
    && apt-get install -y --no-install-recommends wget gnupg unzip \
    && wget -q -O - https://dl-ssl.google.com/linux/linux_signing_key.pub | gpg --dearmor -o /usr/share/keyrings/google-chrome.gpg \
    && echo "deb [arch=amd64 signed-by=/usr/share/keyrings/google-chrome.gpg] http://dl.google.com/linux/chrome/deb/ stable main" > /etc/apt/sources.list.d/google-chrome.list \
    && apt-get update \
    && apt-get install -y --no-install-recommends google-chrome-stable \
    && rm -rf /var/lib/apt/lists/*

WORKDIR /app

# Cache dependencies separately from source for faster rebuilds.
COPY pom.xml .
RUN mvn -B dependency:go-offline

COPY testng.xml .
COPY src ./src

# Exec form so `docker run <image> -Dgroups=suite1` appends args to this command.
ENTRYPOINT ["mvn", "-B", "test"]

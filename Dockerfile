ARG WIREMOCK_VERSION

# Stage 1: Build extensions
FROM gradle:8-jdk11 AS builder

WORKDIR /build

# Copy and build file-helper extension
COPY extensions/file-helper ./file-helper
RUN cd file-helper && gradle build --no-daemon

# Stage 2: Final image
FROM holomekc/wiremock-gui:${WIREMOCK_VERSION}

LABEL org.opencontainers.image.description="WireMock base image with custom extensions"

# Copy built extensions
COPY --from=builder /build/file-helper/build/libs/*.jar /var/wiremock/extensions/

# Default command with extensions enabled
CMD ["--verbose", "--global-response-templating"]

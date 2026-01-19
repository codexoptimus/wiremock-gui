# WireMock with Custom Extensions

Docker image based on [WireMock](https://wiremock.org/) with custom Handlebars extensions for enhanced response templating.

## Features

- Based on [holomekc/wiremock-gui](https://github.com/holomekc/wiremock) (WireMock with GUI)
- Custom Handlebars helpers for response templates
- Multi-architecture support (amd64, arm64)
- Global response templating enabled by default

## Extensions

### file-helper

Read file contents directly in response templates using the `{{file}}` Handlebars helper:

```json
{
  "request": {
    "method": "GET",
    "url": "/api/data"
  },
  "response": {
    "status": 200,
    "body": "{{file 'responses/data.json'}}",
    "headers": {
      "Content-Type": "application/json"
    },
    "transformers": ["response-template"]
  }
}
```

This is useful when you want to:
- Keep large response bodies in separate files
- Reuse the same response content across multiple mappings
- Dynamically include file contents based on request parameters

## Usage

### Quick Start

```bash
docker run -p 8080:8080 your-registry/wiremock:latest
```

### With Custom Mappings

```bash
docker run -p 8080:8080 \
  -v $(pwd)/mappings:/home/wiremock/mappings \
  -v $(pwd)/__files:/home/wiremock/__files \
  your-registry/wiremock:latest
```

### Docker Compose

```yaml
services:
  wiremock:
    image: your-registry/wiremock:latest
    ports:
      - "8080:8080"
    volumes:
      - ./mappings:/home/wiremock/mappings
      - ./__files:/home/wiremock/__files
```

## Building Locally

```bash
docker build \
  --build-arg WIREMOCK_VERSION=3.13.101 \
  -t wiremock:local .
```

## Project Structure

```
.
├── Dockerfile              # Multi-stage build
├── extensions/
│   └── file-helper/        # Custom Handlebars helper extension
│       ├── build.gradle
│       └── src/
└── .github/
    └── workflows/
        └── docker.yml      # CI/CD pipeline
```

## Configuration

The image runs with the following default options:
- `--verbose` - Enable verbose logging
- `--global-response-templating` - Enable response templating for all stubs

To override or add options:

```bash
docker run -p 8080:8080 your-registry/wiremock:latest \
  --verbose \
  --global-response-templating \
  --root-dir=/home/wiremock
```

## License

This project is open source. See the upstream [WireMock license](https://github.com/wiremock/wiremock/blob/master/LICENSE.txt) for details.

package io.github.wiremock.extensions;

import wiremock.com.github.jknack.handlebars.Helper;
import wiremock.com.github.jknack.handlebars.Options;
import com.github.tomakehurst.wiremock.extension.TemplateHelperProviderExtension;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;

/**
 * WireMock extension that provides a 'file' Handlebars helper
 * to read file contents in response templates.
 *
 * Usage in templates:
 *   {{file 'path/to/file.json'}}
 *   {{#base64}}{{file 'path/to/file.json'}}{{/base64}}
 */
public class FileHelperExtension implements TemplateHelperProviderExtension {

    private final Path filesRoot;

    public FileHelperExtension() {
        // Default to __files directory relative to WireMock root
        this.filesRoot = Paths.get(System.getProperty("wiremock.files.root", "__files"));
    }

    @Override
    public String getName() {
        return "file-helper";
    }

    @Override
    public Map<String, Helper<?>> provideTemplateHelpers() {
        Helper<Object> fileHelper = new Helper<Object>() {
            @Override
            public Object apply(Object context, Options options) throws IOException {
                String filePath = context.toString();
                Path fullPath = filesRoot.resolve(filePath);

                if (!Files.exists(fullPath)) {
                    // Try absolute path
                    fullPath = Paths.get(filePath);
                }

                if (!Files.exists(fullPath)) {
                    return "[File not found: " + filePath + "]";
                }

                return Files.readString(fullPath);
            }
        };

        return Map.of("file", fileHelper);
    }
}

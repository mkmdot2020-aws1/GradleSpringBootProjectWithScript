package com.example.sqlconverter;

import net.sf.jsqlparser.JSQLParserException;
import net.sf.jsqlparser.parser.CCJSqlParserUtil;
import net.sf.jsqlparser.statement.Statement;
import net.sf.jsqlparser.util.deparser.StatementDeParser;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.stream.Stream;

@Service
public class SqlConverterService {

    @Value("${sql.source.folder:./sql/source}")
    private String sourceFolder;

    @Value("${sql.target.folder:./sql/target}")
    private String targetFolder;

    @PostConstruct
    public void convertSqlFiles() throws IOException {
        Path sourcePath = Paths.get(sourceFolder);
        Path targetPath = Paths.get(targetFolder);
        Files.createDirectories(targetPath);

        try (Stream<Path> paths = Files.walk(sourcePath)) {
            paths.filter(Files::isRegularFile)
                 .filter(p -> p.toString().endsWith(".sql"))
                 .forEach(this::convertFile);
        }
    }

    private void convertFile(Path sourceFile) {
        try {
            String oracleSql = Files.readString(sourceFile);
            String postgresSql = convertOracleToPostgres(oracleSql);
            Path targetFile = Paths.get(targetFolder, sourceFile.getFileName().toString());
            Files.writeString(targetFile, postgresSql);
        } catch (IOException | JSQLParserException e) {
            e.printStackTrace();
        }
    }

    private String convertOracleToPostgres(String oracleSql) throws JSQLParserException {
        Statement stmt = CCJSqlParserUtil.parse(oracleSql);
        // For simplicity, assuming basic conversion; in reality, more logic needed for differences
        // JSQLParser can help with some conversions, but full conversion requires handling Oracle-specific syntax
        StringBuilder buffer = new StringBuilder();
        StatementDeParser deParser = new StatementDeParser(buffer);
        stmt.accept(deParser);
        return buffer.toString();
    }
}
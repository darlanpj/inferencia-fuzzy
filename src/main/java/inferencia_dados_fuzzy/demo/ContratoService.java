package inferencia_dados_fuzzy.demo;

import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvValidationException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import software.amazon.awssdk.services.dynamodb.model.PutItemRequest;

import java.io.FileReader;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

@Service
public class ContratoService {

    private final DynamoDbClient client;
    private final String tableName;
    private final String csvPath;
    private final TableInitializer tableInitializer;

    public ContratoService(DynamoDbClient client,
                           @Value("${dynamodb.table}") String tableName,
                           @Value("${csv.path}") String csvPath,
                           TableInitializer tableInitializer) {
        this.client = client;
        this.tableName = tableName;
        this.csvPath = csvPath;
        this.tableInitializer = tableInitializer;
    }

    public void createTableIfNotExists() {
        tableInitializer.createTableIfNotExists();
    }

    public void loadCsvAndSave() throws Exception {
        if (!Files.exists(Paths.get(csvPath))) {
            System.out.println("CSV não encontrado em: " + csvPath);
            return;
        }

        try (CSVReader reader = new CSVReader(new FileReader(csvPath))) {
            String[] line;
            while ((line = reader.readNext()) != null) {
                if (line.length < 6) continue;
                Contrato c = new Contrato(
                        line[0].trim(),
                        line[1].trim(),
                        line[2].trim(),
                        line[3].trim(),
                        line[4].trim(),
                        line[5].trim()
                );
                putContrato(c);
            }
        } catch (CsvValidationException e) {
            throw new RuntimeException(e);
        }
    }

    private void putContrato(Contrato c) {
        Map<String, AttributeValue> item = new HashMap<>();
        item.put("id", AttributeValue.builder().s(c.getId()).build());
        item.put("status", AttributeValue.builder().s(c.getStatus()).build());
        item.put("cpf", AttributeValue.builder().s(c.getCpf()).build());
        item.put("cnpj", AttributeValue.builder().s(c.getCnpj()).build());
        item.put("uuid1", AttributeValue.builder().s(c.getUuid1()).build());
        item.put("uuid2", AttributeValue.builder().s(c.getUuid2()).build());

        PutItemRequest req = PutItemRequest.builder()
                .tableName(tableName)
                .item(item)
                .build();
        client.putItem(req);
    }
}

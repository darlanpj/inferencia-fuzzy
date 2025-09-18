package inferencia_dados_fuzzy.demo;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.*;

@Component
public class TableInitializer {

    private final DynamoDbClient client;
    private final String tableName;

    public TableInitializer(DynamoDbClient client, @Value("${dynamodb.table}") String tableName) {
        this.client = client;
        this.tableName = tableName;
    }

    public void createTableIfNotExists() {
        try {
            client.describeTable(DescribeTableRequest.builder().tableName(tableName).build());
            // tabela já existe
        } catch (ResourceNotFoundException e) {
            CreateTableRequest req = CreateTableRequest.builder()
                    .tableName(tableName)
                    .keySchema(KeySchemaElement.builder()
                            .attributeName("id")
                            .keyType(KeyType.HASH)
                            .build())
                    .attributeDefinitions(AttributeDefinition.builder()
                            .attributeName("id")
                            .attributeType(ScalarAttributeType.S)
                            .build())
                    .provisionedThroughput(ProvisionedThroughput.builder()
                            .readCapacityUnits(5L)
                            .writeCapacityUnits(5L)
                            .build())
                    .build();
            client.createTable(req);
        }
    }
}

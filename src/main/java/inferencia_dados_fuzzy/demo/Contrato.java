package inferencia_dados_fuzzy.demo;

public class Contrato {

    private String id;
    private String status;
    private String cpf;
    private String cnpj;
    private String uuid1;
    private String uuid2;

    public Contrato() {}

    public Contrato(String id, String status, String cpf, String cnpj, String uuid1, String uuid2) {
        this.id = id;
        this.status = status;
        this.cpf = cpf;
        this.cnpj = cnpj;
        this.uuid1 = uuid1;
        this.uuid2 = uuid2;
    }

    public String getId() { return id; }
    public String getStatus() { return status; }
    public String getCpf() { return cpf; }
    public String getCnpj() { return cnpj; }
    public String getUuid1() { return uuid1; }
    public String getUuid2() { return uuid2; }

    public void setId(String id) { this.id = id; }
    public void setStatus(String status) { this.status = status; }
    public void setCpf(String cpf) { this.cpf = cpf; }
    public void setCnpj(String cnpj) { this.cnpj = cnpj; }
    public void setUuid1(String uuid1) { this.uuid1 = uuid1; }
    public void setUuid2(String uuid2) { this.uuid2 = uuid2; }
}

package co.sena.adso.dto;

public class SimuladorRedResponse {

    private String binario;
    private String hexadecimal;

    public SimuladorRedResponse() {
    }

    public SimuladorRedResponse(String binario, String hexadecimal) {
        this.binario = binario;
        this.hexadecimal = hexadecimal;
    }

    public String getBinario() {
        return binario;
    }

    public void setBinario(String binario) {
        this.binario = binario;
    }

    public String getHexadecimal() {
        return hexadecimal;
    }

    public void setHexadecimal(String hexadecimal) {
        this.hexadecimal = hexadecimal;
    }
}

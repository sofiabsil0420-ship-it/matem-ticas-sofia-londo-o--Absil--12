package co.sena.adso.dto;

public class SimuladorRedRequest {

    private String ip;

    public SimuladorRedRequest() {
    }

    public SimuladorRedRequest(String ip) {
        this.ip = ip;
    }

    public String getIp() {
        return ip;
    }

    public void setIp(String ip) {
        this.ip = ip;
    }
}

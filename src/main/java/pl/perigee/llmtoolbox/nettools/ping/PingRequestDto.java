package pl.perigee.llmtoolbox.nettools.ping;

public class PingRequestDto {
    public String host;
    public Integer count; // default 4, max maybe 10
}
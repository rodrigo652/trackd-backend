package DTO;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class SpotifyTracksPagingResponse {

    private String href;
    private List<SpotifyTrackResponse> items;
    private Integer limit;
    private String next;
    private Integer offset;
    private String previous;
    private Integer total;
}


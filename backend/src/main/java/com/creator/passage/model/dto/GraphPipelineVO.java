package com.creator.passage.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GraphPipelineVO {

    private String graphName;

    private List<GraphNodeVO> nodes;

    private List<GraphEdgeVO> edges;

    private List<String> interruptNodes;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class GraphNodeVO {
        private String id;
        private String label;
        private String description;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class GraphEdgeVO {
        private String from;
        private String to;
    }
}

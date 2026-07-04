package com.creator.passage.service.impl;

import com.creator.passage.graph.ArticleGraphConfig;
import com.creator.passage.model.dto.GraphPipelineVO;
import com.creator.passage.service.ArticleGraphService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ArticleGraphServiceImpl implements ArticleGraphService {

    @Override
    public GraphPipelineVO getPipelineDefinition() {
        return GraphPipelineVO.builder()
                .graphName("article-creation")
                .nodes(List.of(
                        node(ArticleGraphConfig.NODE_TITLE_GENERATE, "标题生成", "TitleGeneratorAgent"),
                        node(ArticleGraphConfig.NODE_TITLE_CONFIRM, "标题确认", "HITL 人工确认标题"),
                        node(ArticleGraphConfig.NODE_OUTLINE_GENERATE, "大纲生成", "OutlineGeneratorAgent"),
                        node(ArticleGraphConfig.NODE_OUTLINE_EDIT, "大纲编辑", "HITL 人工编辑大纲"),
                        node(ArticleGraphConfig.NODE_CONTENT_GENERATE, "正文生成", "ContentGeneratorAgent"),
                        node(ArticleGraphConfig.NODE_IMAGE_ANALYZE, "配图分析", "ImageAnalyzerAgent"),
                        node(ArticleGraphConfig.NODE_IMAGE_GENERATE, "并行配图", "ParallelImageGenerator"),
                        node(ArticleGraphConfig.NODE_CONTENT_MERGE, "图文合并", "ContentMergerAgent")
                ))
                .edges(List.of(
                        edge("START", ArticleGraphConfig.NODE_TITLE_GENERATE),
                        edge(ArticleGraphConfig.NODE_TITLE_GENERATE, ArticleGraphConfig.NODE_TITLE_CONFIRM),
                        edge(ArticleGraphConfig.NODE_TITLE_CONFIRM, ArticleGraphConfig.NODE_OUTLINE_GENERATE),
                        edge(ArticleGraphConfig.NODE_OUTLINE_GENERATE, ArticleGraphConfig.NODE_OUTLINE_EDIT),
                        edge(ArticleGraphConfig.NODE_OUTLINE_EDIT, ArticleGraphConfig.NODE_CONTENT_GENERATE),
                        edge(ArticleGraphConfig.NODE_CONTENT_GENERATE, ArticleGraphConfig.NODE_IMAGE_ANALYZE),
                        edge(ArticleGraphConfig.NODE_IMAGE_ANALYZE, ArticleGraphConfig.NODE_IMAGE_GENERATE),
                        edge(ArticleGraphConfig.NODE_IMAGE_GENERATE, ArticleGraphConfig.NODE_CONTENT_MERGE),
                        edge(ArticleGraphConfig.NODE_CONTENT_MERGE, "END")
                ))
                .interruptNodes(List.of(
                        ArticleGraphConfig.NODE_TITLE_CONFIRM,
                        ArticleGraphConfig.NODE_OUTLINE_EDIT
                ))
                .build();
    }

    private GraphPipelineVO.GraphNodeVO node(String id, String label, String description) {
        return GraphPipelineVO.GraphNodeVO.builder()
                .id(id)
                .label(label)
                .description(description)
                .build();
    }

    private GraphPipelineVO.GraphEdgeVO edge(String from, String to) {
        return GraphPipelineVO.GraphEdgeVO.builder()
                .from(from)
                .to(to)
                .build();
    }
}

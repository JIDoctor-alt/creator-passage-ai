package com.creator.passage.graph;

import com.alibaba.cloud.ai.graph.CompileConfig;
import com.alibaba.cloud.ai.graph.CompiledGraph;
import com.alibaba.cloud.ai.graph.KeyStrategy;
import com.alibaba.cloud.ai.graph.KeyStrategyFactory;
import com.alibaba.cloud.ai.graph.StateGraph;
import com.alibaba.cloud.ai.graph.checkpoint.config.SaverConfig;
import com.alibaba.cloud.ai.graph.checkpoint.savers.MemorySaver;
import com.alibaba.cloud.ai.graph.exception.GraphStateException;
import com.alibaba.cloud.ai.graph.state.strategy.ReplaceStrategy;
import com.creator.passage.graph.node.ContentGenerateNode;
import com.creator.passage.graph.node.ContentMergeNode;
import com.creator.passage.graph.node.ImageAnalyzeNode;
import com.creator.passage.graph.node.ImageGenerateNode;
import com.creator.passage.graph.node.OutlineEditNode;
import com.creator.passage.graph.node.OutlineGenerateNode;
import com.creator.passage.graph.node.TitleConfirmNode;
import com.creator.passage.graph.node.TitleGenerateNode;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;

import static com.alibaba.cloud.ai.graph.StateGraph.END;
import static com.alibaba.cloud.ai.graph.StateGraph.START;
import static com.alibaba.cloud.ai.graph.action.AsyncNodeAction.node_async;

@Configuration(proxyBeanMethods = false)
public class ArticleGraphConfig {

    public static final String NODE_TITLE_GENERATE = "title_generate";
    public static final String NODE_TITLE_CONFIRM = "title_confirm";
    public static final String NODE_OUTLINE_GENERATE = "outline_generate";
    public static final String NODE_OUTLINE_EDIT = "outline_edit";
    public static final String NODE_CONTENT_GENERATE = "content_generate";
    public static final String NODE_IMAGE_ANALYZE = "image_analyze";
    public static final String NODE_IMAGE_GENERATE = "image_generate";
    public static final String NODE_CONTENT_MERGE = "content_merge";

    @Bean
    public MemorySaver articleGraphMemorySaver() {
        return new MemorySaver();
    }

    @Bean
    public KeyStrategyFactory articleGraphKeyStrategyFactory() {
        return () -> {
            HashMap<String, KeyStrategy> strategies = new HashMap<>();
            strategies.put(ArticleGraphKeys.ARTICLE_ID, new ReplaceStrategy());
            strategies.put(ArticleGraphKeys.TOPIC, new ReplaceStrategy());
            strategies.put(ArticleGraphKeys.STYLE, new ReplaceStrategy());
            strategies.put(ArticleGraphKeys.TITLE, new ReplaceStrategy());
            strategies.put(ArticleGraphKeys.USER_DESCRIPTION, new ReplaceStrategy());
            strategies.put(ArticleGraphKeys.TITLES, new ReplaceStrategy());
            strategies.put(ArticleGraphKeys.OUTLINE, new ReplaceStrategy());
            strategies.put(ArticleGraphKeys.CONTENT, new ReplaceStrategy());
            strategies.put(ArticleGraphKeys.FINAL_CONTENT, new ReplaceStrategy());
            strategies.put(ArticleGraphKeys.PHASE, new ReplaceStrategy());
            strategies.put(ArticleGraphKeys.ERROR_MESSAGE, new ReplaceStrategy());
            strategies.put("image_requirements", new ReplaceStrategy());
            strategies.put("images", new ReplaceStrategy());
            return strategies;
        };
    }

    @Bean
    public CompiledGraph articleCreationGraph(
            KeyStrategyFactory articleGraphKeyStrategyFactory,
            MemorySaver articleGraphMemorySaver,
            TitleGenerateNode titleGenerateNode,
            TitleConfirmNode titleConfirmNode,
            OutlineGenerateNode outlineGenerateNode,
            OutlineEditNode outlineEditNode,
            ContentGenerateNode contentGenerateNode,
            ImageAnalyzeNode imageAnalyzeNode,
            ImageGenerateNode imageGenerateNode,
            ContentMergeNode contentMergeNode) throws GraphStateException {

        StateGraph workflow = new StateGraph("article-creation", articleGraphKeyStrategyFactory)
                .addNode(NODE_TITLE_GENERATE, node_async(titleGenerateNode))
                .addNode(NODE_TITLE_CONFIRM, node_async(titleConfirmNode))
                .addNode(NODE_OUTLINE_GENERATE, node_async(outlineGenerateNode))
                .addNode(NODE_OUTLINE_EDIT, node_async(outlineEditNode))
                .addNode(NODE_CONTENT_GENERATE, node_async(contentGenerateNode))
                .addNode(NODE_IMAGE_ANALYZE, node_async(imageAnalyzeNode))
                .addNode(NODE_IMAGE_GENERATE, node_async(imageGenerateNode))
                .addNode(NODE_CONTENT_MERGE, node_async(contentMergeNode))
                .addEdge(START, NODE_TITLE_GENERATE)
                .addEdge(NODE_TITLE_GENERATE, NODE_TITLE_CONFIRM)
                .addEdge(NODE_TITLE_CONFIRM, NODE_OUTLINE_GENERATE)
                .addEdge(NODE_OUTLINE_GENERATE, NODE_OUTLINE_EDIT)
                .addEdge(NODE_OUTLINE_EDIT, NODE_CONTENT_GENERATE)
                .addEdge(NODE_CONTENT_GENERATE, NODE_IMAGE_ANALYZE)
                .addEdge(NODE_IMAGE_ANALYZE, NODE_IMAGE_GENERATE)
                .addEdge(NODE_IMAGE_GENERATE, NODE_CONTENT_MERGE)
                .addEdge(NODE_CONTENT_MERGE, END);

        CompileConfig compileConfig = CompileConfig.builder()
                .saverConfig(SaverConfig.builder()
                        .register(articleGraphMemorySaver)
                        .build())
                .interruptBefore(NODE_TITLE_CONFIRM)
                .interruptBefore(NODE_OUTLINE_EDIT)
                .build();

        return workflow.compile(compileConfig);
    }
}

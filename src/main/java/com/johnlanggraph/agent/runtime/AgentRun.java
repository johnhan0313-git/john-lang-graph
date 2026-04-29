package com.johnlanggraph.agent.runtime;

import org.bsc.langgraph4j.CompiledGraph;
import org.bsc.langgraph4j.NodeOutput;
import org.bsc.langgraph4j.RunnableConfig;
import org.bsc.langgraph4j.state.AgentState;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

/**
 * 常用执行辅助：优先使用 {@link CompiledGraph#invoke} 取终态；需要逐步观察时迭代 {@link CompiledGraph#stream}。
 */
public final class AgentRun {

    private AgentRun() {
    }

    public static <S extends AgentState> S invoke(CompiledGraph<S> graph, Map<String, Object> inputs) {
        return invoke(graph, inputs, RunnableConfig.builder().build());
    }

    public static <S extends AgentState> S invoke(CompiledGraph<S> graph, Map<String, Object> inputs, RunnableConfig config) {
        return graph.invoke(inputs, config)
                .orElseThrow(() -> new NoSuchElementException("graph returned no final state"));
    }

    public static <S extends AgentState> List<NodeOutput<S>> streamNodes(CompiledGraph<S> graph, Map<String, Object> inputs) {
        return streamNodes(graph, inputs, RunnableConfig.builder().build());
    }

    public static <S extends AgentState> List<NodeOutput<S>> streamNodes(
            CompiledGraph<S> graph,
            Map<String, Object> inputs,
            RunnableConfig config) {
        var out = new ArrayList<NodeOutput<S>>();
        for (var item : graph.stream(inputs, config)) {
            out.add(item);
        }
        return List.copyOf(out);
    }
}

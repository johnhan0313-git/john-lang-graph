package com.johnlanggraph.agent.core;

import org.bsc.langgraph4j.GraphStateException;
import org.bsc.langgraph4j.StateGraph;
import org.bsc.langgraph4j.action.AsyncCommandAction;
import org.bsc.langgraph4j.action.AsyncEdgeAction;
import org.bsc.langgraph4j.action.AsyncNodeAction;
import org.bsc.langgraph4j.action.AsyncNodeActionWithConfig;
import org.bsc.langgraph4j.state.AgentState;

import java.util.Map;
import java.util.Objects;

import static org.bsc.langgraph4j.action.AsyncNodeAction.node_async;

/**
 * 在节点名上增加模块前缀，避免多模块组合时发生命名冲突。
 */
public final class GraphContribution<S extends AgentState> {

    private final StateGraph<S> graph;
    private final String idPrefix;

    public GraphContribution(StateGraph<S> graph, String idPrefix) {
        this.graph = Objects.requireNonNull(graph, "graph");
        this.idPrefix = normalizePrefix(Objects.requireNonNull(idPrefix, "idPrefix"));
    }

    public StateGraph<S> graph() {
        return graph;
    }

    public String idPrefix() {
        return idPrefix;
    }

    public String nodeId(String localName) {
        return idPrefix + Objects.requireNonNull(localName, "localName");
    }

    public GraphContribution<S> addNode(String localName, AsyncNodeAction<S> action) throws GraphStateException {
        graph.addNode(nodeId(localName), action);
        return this;
    }

    public GraphContribution<S> addSyncNode(String localName, NodeActionAdapter<S> action) throws GraphStateException {
        graph.addNode(nodeId(localName), node_async(action::apply));
        return this;
    }

    public GraphContribution<S> addNode(String localName, AsyncNodeActionWithConfig<S> action) throws GraphStateException {
        graph.addNode(nodeId(localName), action);
        return this;
    }

    public GraphContribution<S> addEdge(String fromLocal, String toLocal) throws GraphStateException {
        graph.addEdge(qualifyEndpoint(fromLocal), qualifyEndpoint(toLocal));
        return this;
    }

    public GraphContribution<S> addConditionalEdges(
            String fromLocal,
            AsyncCommandAction<S> router,
            Map<String, String> mapping) throws GraphStateException {
        graph.addConditionalEdges(nodeId(fromLocal), router, mapKeysToQualified(mapping));
        return this;
    }

    public GraphContribution<S> addConditionalEdges(
            String fromLocal,
            AsyncEdgeAction<S> router,
            Map<String, String> mapping) throws GraphStateException {
        graph.addConditionalEdges(nodeId(fromLocal), router, mapKeysToQualified(mapping));
        return this;
    }

    private String qualifyEndpoint(String name) {
        if (StateGraphRef.isReserved(name)) {
            return name;
        }
        return nodeId(name);
    }

    private Map<String, String> mapKeysToQualified(Map<String, String> mapping) {
        return mapping.entrySet().stream()
                .collect(java.util.stream.Collectors.toUnmodifiableMap(
                        Map.Entry::getKey,
                        e -> qualifyEndpoint(e.getValue())));
    }

    private static String normalizePrefix(String raw) {
        if (raw.isEmpty()) {
            return raw;
        }
        return raw.endsWith(".") ? raw : raw + ".";
    }

    @FunctionalInterface
    public interface NodeActionAdapter<S extends AgentState> {
        java.util.Map<String, Object> apply(S state);
    }
}

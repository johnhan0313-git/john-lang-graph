package com.johnlanggraph.agent.core;

import org.bsc.langgraph4j.GraphStateException;
import org.bsc.langgraph4j.StateGraph;
import org.bsc.langgraph4j.state.AgentState;
import org.bsc.langgraph4j.state.AgentStateFactory;
import org.bsc.langgraph4j.state.Channel;

import java.util.List;
import java.util.Map;
import java.util.Objects;

import static com.johnlanggraph.agent.core.StateGraphRef.END;
import static com.johnlanggraph.agent.core.StateGraphRef.START;

/**
 * 将多个 {@link ChainedAgentModule} 按顺序接到同一张 {@link StateGraph} 上：START → 首模块 → … → 末模块 → END。
 */
public final class ChainedModuleComposer {

    private ChainedModuleComposer() {
    }

    public static <S extends AgentState> StateGraph<S> compose(
            Map<String, Channel<?>> schema,
            AgentStateFactory<S> stateFactory,
            List<? extends ChainedAgentModule<S>> chain) throws GraphStateException {
        var modules = List.copyOf(Objects.requireNonNull(chain, "chain"));
        if (modules.isEmpty()) {
            throw new IllegalArgumentException("chain must not be empty");
        }
        var graph = new StateGraph<>(schema, stateFactory);
        ChainedAgentModule<S> previous = null;
        for (var module : modules) {
            var ctx = new GraphContribution<>(graph, module.moduleName());
            module.register(ctx);
            if (previous != null) {
                var prevCtx = new GraphContribution<>(graph, previous.moduleName());
                graph.addEdge(
                        prevCtx.nodeId(previous.exitNode()),
                        ctx.nodeId(module.entryNode()));
            }
            previous = module;
        }
        var first = modules.get(0);
        var last = modules.get(modules.size() - 1);
        var firstCtx = new GraphContribution<>(graph, first.moduleName());
        var lastCtx = new GraphContribution<>(graph, last.moduleName());
        graph.addEdge(START, firstCtx.nodeId(first.entryNode()));
        graph.addEdge(lastCtx.nodeId(last.exitNode()), END);
        return graph;
    }
}

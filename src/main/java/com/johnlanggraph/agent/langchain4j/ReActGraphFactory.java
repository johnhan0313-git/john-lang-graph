package com.johnlanggraph.agent.langchain4j;

import org.bsc.langgraph4j.CompileConfig;
import org.bsc.langgraph4j.CompiledGraph;
import org.bsc.langgraph4j.GraphStateException;
import org.bsc.langgraph4j.StateGraph;
import org.bsc.langgraph4j.agentexecutor.AgentExecutor;

import java.util.function.Consumer;

/**
 * 基于官方 {@link AgentExecutor}（ReAct 循环）的 LangChain4j 图构建，通过 {@code Consumer} 保持可配置、可单测的扩展点。
 */
public final class ReActGraphFactory {

    private ReActGraphFactory() {
    }

    public static StateGraph<AgentExecutor.State> build(Consumer<AgentExecutor.Builder> configure) throws GraphStateException {
        var builder = AgentExecutor.builder();
        configure.accept(builder);
        return builder.build();
    }

    public static CompiledGraph<AgentExecutor.State> compile(Consumer<AgentExecutor.Builder> configure) throws GraphStateException {
        return build(configure).compile();
    }

    public static CompiledGraph<AgentExecutor.State> compile(Consumer<AgentExecutor.Builder> configure, CompileConfig compileConfig)
            throws GraphStateException {
        return build(configure).compile(compileConfig);
    }
}

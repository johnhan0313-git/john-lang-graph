package com.johnlanggraph.agent.core;

import org.bsc.langgraph4j.GraphStateException;
import org.bsc.langgraph4j.state.AgentState;

/**
 * 可插拔的图逻辑单元：在共享的 org.bsc.langgraph4j.StateGraph 上注册带命名空间前缀的节点与边。
 */
@FunctionalInterface
public interface AgentModule<S extends AgentState> {

    void register(GraphContribution<S> ctx) throws GraphStateException;
}

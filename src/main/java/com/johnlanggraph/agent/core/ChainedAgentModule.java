package com.johnlanggraph.agent.core;

import org.bsc.langgraph4j.state.AgentState;

/**
 * 支持顺序编排的模块：声明本模块的入口/出口（局部名，不含前缀），由
 * {@link ChainedModuleComposer} 与 START/END 及前后模块自动连线。
 */
public interface ChainedAgentModule<S extends AgentState> extends AgentModule<S> {

    /**
     * 用于节点命名空间，默认类名，保证多实例时可覆盖。
     */
    default String moduleName() {
        return getClass().getSimpleName();
    }

    String entryNode();

    String exitNode();
}

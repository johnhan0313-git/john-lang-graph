package com.johnlanggraph.agent.core;

import org.bsc.langgraph4j.StateGraph;

/**
 * 图入口/出口常量，与 {@link StateGraph#START}、{@link StateGraph#END} 对齐。
 */
public final class StateGraphRef {

    public static final String START = StateGraph.START;
    public static final String END = StateGraph.END;

    private StateGraphRef() {
    }

    public static boolean isReserved(String name) {
        return StateGraph.START.equals(name) || StateGraph.END.equals(name);
    }
}

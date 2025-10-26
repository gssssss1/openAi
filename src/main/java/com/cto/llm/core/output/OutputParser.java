package com.cto.llm.core.output;

import com.cto.llm.core.result.Result;

public interface OutputParser<T> {

    T parse(Result result);

    boolean supportsFormat(String format);

    String getFormatInstructions();
}

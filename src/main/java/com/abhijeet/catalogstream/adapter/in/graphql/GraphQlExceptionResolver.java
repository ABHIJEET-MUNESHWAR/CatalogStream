package com.abhijeet.catalogstream.adapter.in.graphql;

import com.abhijeet.catalogstream.domain.exception.InvalidFeedException;
import com.abhijeet.catalogstream.domain.exception.ProductNotFoundException;
import graphql.GraphQLError;
import graphql.GraphqlErrorBuilder;
import graphql.schema.DataFetchingEnvironment;
import org.springframework.graphql.execution.DataFetcherExceptionResolverAdapter;
import org.springframework.graphql.execution.ErrorType;
import org.springframework.stereotype.Component;

/**
 * Maps domain exceptions to typed GraphQL errors, so clients receive a clean, categorised error
 * instead of a leaked stack trace (guideline: never surface raw internals).
 */
@Component
public class GraphQlExceptionResolver extends DataFetcherExceptionResolverAdapter {

    @Override
    protected GraphQLError resolveToSingleError(Throwable ex, DataFetchingEnvironment env) {
        if (ex instanceof ProductNotFoundException) {
            return build(ex, env, ErrorType.NOT_FOUND);
        }
        if (ex instanceof InvalidFeedException || ex instanceof IllegalArgumentException) {
            return build(ex, env, ErrorType.BAD_REQUEST);
        }
        return null;
    }

    private static GraphQLError build(Throwable ex, DataFetchingEnvironment env, ErrorType type) {
        return GraphqlErrorBuilder.newError(env)
                .errorType(type)
                .message(ex.getMessage())
                .build();
    }
}

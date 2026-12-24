package hai704i.hotel.serveur.grpc;

import io.grpc.Context;
import io.grpc.Contexts;
import io.grpc.Metadata;
import io.grpc.ServerCall;
import io.grpc.ServerCallHandler;
import io.grpc.ServerInterceptor;

import org.springframework.grpc.server.GlobalServerInterceptor;
import org.springframework.stereotype.Component;

@Component
@GlobalServerInterceptor
public class MetadonneesAgenceInterceptor
        implements ServerInterceptor {

    private static final Metadata.Key<String> AGENCY_ID =
            Metadata.Key.of(
                    "x-agency-id",
                    Metadata.ASCII_STRING_MARSHALLER
            );

    private static final Metadata.Key<String> AGENCY_SECRET =
            Metadata.Key.of(
                    "x-agency-secret",
                    Metadata.ASCII_STRING_MARSHALLER
            );

    public static final Context.Key<String> ID_AGENCE =
            Context.key("agency-id");

    public static final Context.Key<String> SECRET_AGENCE =
            Context.key("agency-secret");

    @Override
    public <ReqT, RespT> ServerCall.Listener<ReqT> interceptCall(
            ServerCall<ReqT, RespT> call,
            Metadata headers,
            ServerCallHandler<ReqT, RespT> next
    ) {

        String id = headers.get(AGENCY_ID);
        String secret = headers.get(AGENCY_SECRET);

        Context context = Context.current()
                .withValue(ID_AGENCE, id)
                .withValue(SECRET_AGENCE, secret);

        return Contexts.interceptCall(
                context,
                call,
                headers,
                next
        );
    }
}
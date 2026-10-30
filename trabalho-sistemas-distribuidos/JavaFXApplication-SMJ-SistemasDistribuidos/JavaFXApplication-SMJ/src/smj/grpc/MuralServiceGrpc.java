package smj.grpc;

import static io.grpc.MethodDescriptor.generateFullMethodName;

/**
 * <pre>
 * ============================================================
 * Serviço 1: MuralService — Migração do socket existente
 * Substitui a comunicação Socket/ObjectStream do Mural de Avisos
 * ============================================================
 * </pre>
 */
@javax.annotation.Generated(
    value = "by gRPC proto compiler (version 1.68.1)",
    comments = "Source: smj.proto")
@io.grpc.stub.annotations.GrpcGenerated
public final class MuralServiceGrpc {

  private MuralServiceGrpc() {}

  public static final java.lang.String SERVICE_NAME = "smj.MuralService";

  // Static method descriptors that strictly reflect the proto.
  private static volatile io.grpc.MethodDescriptor<smj.grpc.MuralRequest,
      smj.grpc.MuralResponse> getConsultarMuralMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "ConsultarMural",
      requestType = smj.grpc.MuralRequest.class,
      responseType = smj.grpc.MuralResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<smj.grpc.MuralRequest,
      smj.grpc.MuralResponse> getConsultarMuralMethod() {
    io.grpc.MethodDescriptor<smj.grpc.MuralRequest, smj.grpc.MuralResponse> getConsultarMuralMethod;
    if ((getConsultarMuralMethod = MuralServiceGrpc.getConsultarMuralMethod) == null) {
      synchronized (MuralServiceGrpc.class) {
        if ((getConsultarMuralMethod = MuralServiceGrpc.getConsultarMuralMethod) == null) {
          MuralServiceGrpc.getConsultarMuralMethod = getConsultarMuralMethod =
              io.grpc.MethodDescriptor.<smj.grpc.MuralRequest, smj.grpc.MuralResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "ConsultarMural"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  smj.grpc.MuralRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  smj.grpc.MuralResponse.getDefaultInstance()))
              .setSchemaDescriptor(new MuralServiceMethodDescriptorSupplier("ConsultarMural"))
              .build();
        }
      }
    }
    return getConsultarMuralMethod;
  }

  /**
   * Creates a new async stub that supports all call types for the service
   */
  public static MuralServiceStub newStub(io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<MuralServiceStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<MuralServiceStub>() {
        @java.lang.Override
        public MuralServiceStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new MuralServiceStub(channel, callOptions);
        }
      };
    return MuralServiceStub.newStub(factory, channel);
  }

  /**
   * Creates a new blocking-style stub that supports unary and streaming output calls on the service
   */
  public static MuralServiceBlockingStub newBlockingStub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<MuralServiceBlockingStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<MuralServiceBlockingStub>() {
        @java.lang.Override
        public MuralServiceBlockingStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new MuralServiceBlockingStub(channel, callOptions);
        }
      };
    return MuralServiceBlockingStub.newStub(factory, channel);
  }

  /**
   * Creates a new ListenableFuture-style stub that supports unary calls on the service
   */
  public static MuralServiceFutureStub newFutureStub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<MuralServiceFutureStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<MuralServiceFutureStub>() {
        @java.lang.Override
        public MuralServiceFutureStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new MuralServiceFutureStub(channel, callOptions);
        }
      };
    return MuralServiceFutureStub.newStub(factory, channel);
  }

  /**
   * <pre>
   * ============================================================
   * Serviço 1: MuralService — Migração do socket existente
   * Substitui a comunicação Socket/ObjectStream do Mural de Avisos
   * ============================================================
   * </pre>
   */
  public interface AsyncService {

    /**
     * <pre>
     * Envia ID do grupo (1-10), recebe ranking + avisos
     * </pre>
     */
    default void consultarMural(smj.grpc.MuralRequest request,
        io.grpc.stub.StreamObserver<smj.grpc.MuralResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getConsultarMuralMethod(), responseObserver);
    }
  }

  /**
   * Base class for the server implementation of the service MuralService.
   * <pre>
   * ============================================================
   * Serviço 1: MuralService — Migração do socket existente
   * Substitui a comunicação Socket/ObjectStream do Mural de Avisos
   * ============================================================
   * </pre>
   */
  public static abstract class MuralServiceImplBase
      implements io.grpc.BindableService, AsyncService {

    @java.lang.Override public final io.grpc.ServerServiceDefinition bindService() {
      return MuralServiceGrpc.bindService(this);
    }
  }

  /**
   * A stub to allow clients to do asynchronous rpc calls to service MuralService.
   * <pre>
   * ============================================================
   * Serviço 1: MuralService — Migração do socket existente
   * Substitui a comunicação Socket/ObjectStream do Mural de Avisos
   * ============================================================
   * </pre>
   */
  public static final class MuralServiceStub
      extends io.grpc.stub.AbstractAsyncStub<MuralServiceStub> {
    private MuralServiceStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected MuralServiceStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new MuralServiceStub(channel, callOptions);
    }

    /**
     * <pre>
     * Envia ID do grupo (1-10), recebe ranking + avisos
     * </pre>
     */
    public void consultarMural(smj.grpc.MuralRequest request,
        io.grpc.stub.StreamObserver<smj.grpc.MuralResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getConsultarMuralMethod(), getCallOptions()), request, responseObserver);
    }
  }

  /**
   * A stub to allow clients to do synchronous rpc calls to service MuralService.
   * <pre>
   * ============================================================
   * Serviço 1: MuralService — Migração do socket existente
   * Substitui a comunicação Socket/ObjectStream do Mural de Avisos
   * ============================================================
   * </pre>
   */
  public static final class MuralServiceBlockingStub
      extends io.grpc.stub.AbstractBlockingStub<MuralServiceBlockingStub> {
    private MuralServiceBlockingStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected MuralServiceBlockingStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new MuralServiceBlockingStub(channel, callOptions);
    }

    /**
     * <pre>
     * Envia ID do grupo (1-10), recebe ranking + avisos
     * </pre>
     */
    public smj.grpc.MuralResponse consultarMural(smj.grpc.MuralRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getConsultarMuralMethod(), getCallOptions(), request);
    }
  }

  /**
   * A stub to allow clients to do ListenableFuture-style rpc calls to service MuralService.
   * <pre>
   * ============================================================
   * Serviço 1: MuralService — Migração do socket existente
   * Substitui a comunicação Socket/ObjectStream do Mural de Avisos
   * ============================================================
   * </pre>
   */
  public static final class MuralServiceFutureStub
      extends io.grpc.stub.AbstractFutureStub<MuralServiceFutureStub> {
    private MuralServiceFutureStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected MuralServiceFutureStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new MuralServiceFutureStub(channel, callOptions);
    }

    /**
     * <pre>
     * Envia ID do grupo (1-10), recebe ranking + avisos
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<smj.grpc.MuralResponse> consultarMural(
        smj.grpc.MuralRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getConsultarMuralMethod(), getCallOptions()), request);
    }
  }

  private static final int METHODID_CONSULTAR_MURAL = 0;

  private static final class MethodHandlers<Req, Resp> implements
      io.grpc.stub.ServerCalls.UnaryMethod<Req, Resp>,
      io.grpc.stub.ServerCalls.ServerStreamingMethod<Req, Resp>,
      io.grpc.stub.ServerCalls.ClientStreamingMethod<Req, Resp>,
      io.grpc.stub.ServerCalls.BidiStreamingMethod<Req, Resp> {
    private final AsyncService serviceImpl;
    private final int methodId;

    MethodHandlers(AsyncService serviceImpl, int methodId) {
      this.serviceImpl = serviceImpl;
      this.methodId = methodId;
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("unchecked")
    public void invoke(Req request, io.grpc.stub.StreamObserver<Resp> responseObserver) {
      switch (methodId) {
        case METHODID_CONSULTAR_MURAL:
          serviceImpl.consultarMural((smj.grpc.MuralRequest) request,
              (io.grpc.stub.StreamObserver<smj.grpc.MuralResponse>) responseObserver);
          break;
        default:
          throw new AssertionError();
      }
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("unchecked")
    public io.grpc.stub.StreamObserver<Req> invoke(
        io.grpc.stub.StreamObserver<Resp> responseObserver) {
      switch (methodId) {
        default:
          throw new AssertionError();
      }
    }
  }

  public static final io.grpc.ServerServiceDefinition bindService(AsyncService service) {
    return io.grpc.ServerServiceDefinition.builder(getServiceDescriptor())
        .addMethod(
          getConsultarMuralMethod(),
          io.grpc.stub.ServerCalls.asyncUnaryCall(
            new MethodHandlers<
              smj.grpc.MuralRequest,
              smj.grpc.MuralResponse>(
                service, METHODID_CONSULTAR_MURAL)))
        .build();
  }

  private static abstract class MuralServiceBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoFileDescriptorSupplier, io.grpc.protobuf.ProtoServiceDescriptorSupplier {
    MuralServiceBaseDescriptorSupplier() {}

    @java.lang.Override
    public com.google.protobuf.Descriptors.FileDescriptor getFileDescriptor() {
      return smj.grpc.SmjProto.getDescriptor();
    }

    @java.lang.Override
    public com.google.protobuf.Descriptors.ServiceDescriptor getServiceDescriptor() {
      return getFileDescriptor().findServiceByName("MuralService");
    }
  }

  private static final class MuralServiceFileDescriptorSupplier
      extends MuralServiceBaseDescriptorSupplier {
    MuralServiceFileDescriptorSupplier() {}
  }

  private static final class MuralServiceMethodDescriptorSupplier
      extends MuralServiceBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoMethodDescriptorSupplier {
    private final java.lang.String methodName;

    MuralServiceMethodDescriptorSupplier(java.lang.String methodName) {
      this.methodName = methodName;
    }

    @java.lang.Override
    public com.google.protobuf.Descriptors.MethodDescriptor getMethodDescriptor() {
      return getServiceDescriptor().findMethodByName(methodName);
    }
  }

  private static volatile io.grpc.ServiceDescriptor serviceDescriptor;

  public static io.grpc.ServiceDescriptor getServiceDescriptor() {
    io.grpc.ServiceDescriptor result = serviceDescriptor;
    if (result == null) {
      synchronized (MuralServiceGrpc.class) {
        result = serviceDescriptor;
        if (result == null) {
          serviceDescriptor = result = io.grpc.ServiceDescriptor.newBuilder(SERVICE_NAME)
              .setSchemaDescriptor(new MuralServiceFileDescriptorSupplier())
              .addMethod(getConsultarMuralMethod())
              .build();
        }
      }
    }
    return result;
  }
}

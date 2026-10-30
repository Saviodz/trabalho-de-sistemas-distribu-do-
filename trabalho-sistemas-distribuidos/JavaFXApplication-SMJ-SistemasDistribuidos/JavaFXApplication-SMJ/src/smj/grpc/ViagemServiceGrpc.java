package smj.grpc;

import static io.grpc.MethodDescriptor.generateFullMethodName;

/**
 * <pre>
 * ============================================================
 * Serviço 2: ViagemService — Funcionalidade de negócio real
 * Consultas detalhadas ao banco PostgreSQL via gRPC
 * ============================================================
 * </pre>
 */
@javax.annotation.Generated(
    value = "by gRPC proto compiler (version 1.68.1)",
    comments = "Source: smj.proto")
@io.grpc.stub.annotations.GrpcGenerated
public final class ViagemServiceGrpc {

  private ViagemServiceGrpc() {}

  public static final java.lang.String SERVICE_NAME = "smj.ViagemService";

  // Static method descriptors that strictly reflect the proto.
  private static volatile io.grpc.MethodDescriptor<smj.grpc.ViagemRequest,
      smj.grpc.ViagemDetalhadaResponse> getGetViagemDetalhadaMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "GetViagemDetalhada",
      requestType = smj.grpc.ViagemRequest.class,
      responseType = smj.grpc.ViagemDetalhadaResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<smj.grpc.ViagemRequest,
      smj.grpc.ViagemDetalhadaResponse> getGetViagemDetalhadaMethod() {
    io.grpc.MethodDescriptor<smj.grpc.ViagemRequest, smj.grpc.ViagemDetalhadaResponse> getGetViagemDetalhadaMethod;
    if ((getGetViagemDetalhadaMethod = ViagemServiceGrpc.getGetViagemDetalhadaMethod) == null) {
      synchronized (ViagemServiceGrpc.class) {
        if ((getGetViagemDetalhadaMethod = ViagemServiceGrpc.getGetViagemDetalhadaMethod) == null) {
          ViagemServiceGrpc.getGetViagemDetalhadaMethod = getGetViagemDetalhadaMethod =
              io.grpc.MethodDescriptor.<smj.grpc.ViagemRequest, smj.grpc.ViagemDetalhadaResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "GetViagemDetalhada"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  smj.grpc.ViagemRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  smj.grpc.ViagemDetalhadaResponse.getDefaultInstance()))
              .setSchemaDescriptor(new ViagemServiceMethodDescriptorSupplier("GetViagemDetalhada"))
              .build();
        }
      }
    }
    return getGetViagemDetalhadaMethod;
  }

  private static volatile io.grpc.MethodDescriptor<smj.grpc.AlunoRequest,
      smj.grpc.AlunoResponse> getGetAlunoMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "GetAluno",
      requestType = smj.grpc.AlunoRequest.class,
      responseType = smj.grpc.AlunoResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<smj.grpc.AlunoRequest,
      smj.grpc.AlunoResponse> getGetAlunoMethod() {
    io.grpc.MethodDescriptor<smj.grpc.AlunoRequest, smj.grpc.AlunoResponse> getGetAlunoMethod;
    if ((getGetAlunoMethod = ViagemServiceGrpc.getGetAlunoMethod) == null) {
      synchronized (ViagemServiceGrpc.class) {
        if ((getGetAlunoMethod = ViagemServiceGrpc.getGetAlunoMethod) == null) {
          ViagemServiceGrpc.getGetAlunoMethod = getGetAlunoMethod =
              io.grpc.MethodDescriptor.<smj.grpc.AlunoRequest, smj.grpc.AlunoResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "GetAluno"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  smj.grpc.AlunoRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  smj.grpc.AlunoResponse.getDefaultInstance()))
              .setSchemaDescriptor(new ViagemServiceMethodDescriptorSupplier("GetAluno"))
              .build();
        }
      }
    }
    return getGetAlunoMethod;
  }

  private static volatile io.grpc.MethodDescriptor<smj.grpc.MotoristaRequest,
      smj.grpc.MotoristaResponse> getGetMotoristaMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "GetMotorista",
      requestType = smj.grpc.MotoristaRequest.class,
      responseType = smj.grpc.MotoristaResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<smj.grpc.MotoristaRequest,
      smj.grpc.MotoristaResponse> getGetMotoristaMethod() {
    io.grpc.MethodDescriptor<smj.grpc.MotoristaRequest, smj.grpc.MotoristaResponse> getGetMotoristaMethod;
    if ((getGetMotoristaMethod = ViagemServiceGrpc.getGetMotoristaMethod) == null) {
      synchronized (ViagemServiceGrpc.class) {
        if ((getGetMotoristaMethod = ViagemServiceGrpc.getGetMotoristaMethod) == null) {
          ViagemServiceGrpc.getGetMotoristaMethod = getGetMotoristaMethod =
              io.grpc.MethodDescriptor.<smj.grpc.MotoristaRequest, smj.grpc.MotoristaResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "GetMotorista"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  smj.grpc.MotoristaRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  smj.grpc.MotoristaResponse.getDefaultInstance()))
              .setSchemaDescriptor(new ViagemServiceMethodDescriptorSupplier("GetMotorista"))
              .build();
        }
      }
    }
    return getGetMotoristaMethod;
  }

  /**
   * Creates a new async stub that supports all call types for the service
   */
  public static ViagemServiceStub newStub(io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<ViagemServiceStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<ViagemServiceStub>() {
        @java.lang.Override
        public ViagemServiceStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new ViagemServiceStub(channel, callOptions);
        }
      };
    return ViagemServiceStub.newStub(factory, channel);
  }

  /**
   * Creates a new blocking-style stub that supports unary and streaming output calls on the service
   */
  public static ViagemServiceBlockingStub newBlockingStub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<ViagemServiceBlockingStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<ViagemServiceBlockingStub>() {
        @java.lang.Override
        public ViagemServiceBlockingStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new ViagemServiceBlockingStub(channel, callOptions);
        }
      };
    return ViagemServiceBlockingStub.newStub(factory, channel);
  }

  /**
   * Creates a new ListenableFuture-style stub that supports unary calls on the service
   */
  public static ViagemServiceFutureStub newFutureStub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<ViagemServiceFutureStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<ViagemServiceFutureStub>() {
        @java.lang.Override
        public ViagemServiceFutureStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new ViagemServiceFutureStub(channel, callOptions);
        }
      };
    return ViagemServiceFutureStub.newStub(factory, channel);
  }

  /**
   * <pre>
   * ============================================================
   * Serviço 2: ViagemService — Funcionalidade de negócio real
   * Consultas detalhadas ao banco PostgreSQL via gRPC
   * ============================================================
   * </pre>
   */
  public interface AsyncService {

    /**
     * <pre>
     * Envia ID da viagem, recebe detalhes completos
     * (motorista, alunos embarcados, rota, horários, status)
     * </pre>
     */
    default void getViagemDetalhada(smj.grpc.ViagemRequest request,
        io.grpc.stub.StreamObserver<smj.grpc.ViagemDetalhadaResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getGetViagemDetalhadaMethod(), responseObserver);
    }

    /**
     * <pre>
     * Envia ID do aluno, recebe dados completos de cadastro
     * </pre>
     */
    default void getAluno(smj.grpc.AlunoRequest request,
        io.grpc.stub.StreamObserver<smj.grpc.AlunoResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getGetAlunoMethod(), responseObserver);
    }

    /**
     * <pre>
     * Envia ID do motorista, recebe dados + viagens associadas
     * </pre>
     */
    default void getMotorista(smj.grpc.MotoristaRequest request,
        io.grpc.stub.StreamObserver<smj.grpc.MotoristaResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getGetMotoristaMethod(), responseObserver);
    }
  }

  /**
   * Base class for the server implementation of the service ViagemService.
   * <pre>
   * ============================================================
   * Serviço 2: ViagemService — Funcionalidade de negócio real
   * Consultas detalhadas ao banco PostgreSQL via gRPC
   * ============================================================
   * </pre>
   */
  public static abstract class ViagemServiceImplBase
      implements io.grpc.BindableService, AsyncService {

    @java.lang.Override public final io.grpc.ServerServiceDefinition bindService() {
      return ViagemServiceGrpc.bindService(this);
    }
  }

  /**
   * A stub to allow clients to do asynchronous rpc calls to service ViagemService.
   * <pre>
   * ============================================================
   * Serviço 2: ViagemService — Funcionalidade de negócio real
   * Consultas detalhadas ao banco PostgreSQL via gRPC
   * ============================================================
   * </pre>
   */
  public static final class ViagemServiceStub
      extends io.grpc.stub.AbstractAsyncStub<ViagemServiceStub> {
    private ViagemServiceStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected ViagemServiceStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new ViagemServiceStub(channel, callOptions);
    }

    /**
     * <pre>
     * Envia ID da viagem, recebe detalhes completos
     * (motorista, alunos embarcados, rota, horários, status)
     * </pre>
     */
    public void getViagemDetalhada(smj.grpc.ViagemRequest request,
        io.grpc.stub.StreamObserver<smj.grpc.ViagemDetalhadaResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getGetViagemDetalhadaMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     * <pre>
     * Envia ID do aluno, recebe dados completos de cadastro
     * </pre>
     */
    public void getAluno(smj.grpc.AlunoRequest request,
        io.grpc.stub.StreamObserver<smj.grpc.AlunoResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getGetAlunoMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     * <pre>
     * Envia ID do motorista, recebe dados + viagens associadas
     * </pre>
     */
    public void getMotorista(smj.grpc.MotoristaRequest request,
        io.grpc.stub.StreamObserver<smj.grpc.MotoristaResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getGetMotoristaMethod(), getCallOptions()), request, responseObserver);
    }
  }

  /**
   * A stub to allow clients to do synchronous rpc calls to service ViagemService.
   * <pre>
   * ============================================================
   * Serviço 2: ViagemService — Funcionalidade de negócio real
   * Consultas detalhadas ao banco PostgreSQL via gRPC
   * ============================================================
   * </pre>
   */
  public static final class ViagemServiceBlockingStub
      extends io.grpc.stub.AbstractBlockingStub<ViagemServiceBlockingStub> {
    private ViagemServiceBlockingStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected ViagemServiceBlockingStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new ViagemServiceBlockingStub(channel, callOptions);
    }

    /**
     * <pre>
     * Envia ID da viagem, recebe detalhes completos
     * (motorista, alunos embarcados, rota, horários, status)
     * </pre>
     */
    public smj.grpc.ViagemDetalhadaResponse getViagemDetalhada(smj.grpc.ViagemRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getGetViagemDetalhadaMethod(), getCallOptions(), request);
    }

    /**
     * <pre>
     * Envia ID do aluno, recebe dados completos de cadastro
     * </pre>
     */
    public smj.grpc.AlunoResponse getAluno(smj.grpc.AlunoRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getGetAlunoMethod(), getCallOptions(), request);
    }

    /**
     * <pre>
     * Envia ID do motorista, recebe dados + viagens associadas
     * </pre>
     */
    public smj.grpc.MotoristaResponse getMotorista(smj.grpc.MotoristaRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getGetMotoristaMethod(), getCallOptions(), request);
    }
  }

  /**
   * A stub to allow clients to do ListenableFuture-style rpc calls to service ViagemService.
   * <pre>
   * ============================================================
   * Serviço 2: ViagemService — Funcionalidade de negócio real
   * Consultas detalhadas ao banco PostgreSQL via gRPC
   * ============================================================
   * </pre>
   */
  public static final class ViagemServiceFutureStub
      extends io.grpc.stub.AbstractFutureStub<ViagemServiceFutureStub> {
    private ViagemServiceFutureStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected ViagemServiceFutureStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new ViagemServiceFutureStub(channel, callOptions);
    }

    /**
     * <pre>
     * Envia ID da viagem, recebe detalhes completos
     * (motorista, alunos embarcados, rota, horários, status)
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<smj.grpc.ViagemDetalhadaResponse> getViagemDetalhada(
        smj.grpc.ViagemRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getGetViagemDetalhadaMethod(), getCallOptions()), request);
    }

    /**
     * <pre>
     * Envia ID do aluno, recebe dados completos de cadastro
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<smj.grpc.AlunoResponse> getAluno(
        smj.grpc.AlunoRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getGetAlunoMethod(), getCallOptions()), request);
    }

    /**
     * <pre>
     * Envia ID do motorista, recebe dados + viagens associadas
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<smj.grpc.MotoristaResponse> getMotorista(
        smj.grpc.MotoristaRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getGetMotoristaMethod(), getCallOptions()), request);
    }
  }

  private static final int METHODID_GET_VIAGEM_DETALHADA = 0;
  private static final int METHODID_GET_ALUNO = 1;
  private static final int METHODID_GET_MOTORISTA = 2;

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
        case METHODID_GET_VIAGEM_DETALHADA:
          serviceImpl.getViagemDetalhada((smj.grpc.ViagemRequest) request,
              (io.grpc.stub.StreamObserver<smj.grpc.ViagemDetalhadaResponse>) responseObserver);
          break;
        case METHODID_GET_ALUNO:
          serviceImpl.getAluno((smj.grpc.AlunoRequest) request,
              (io.grpc.stub.StreamObserver<smj.grpc.AlunoResponse>) responseObserver);
          break;
        case METHODID_GET_MOTORISTA:
          serviceImpl.getMotorista((smj.grpc.MotoristaRequest) request,
              (io.grpc.stub.StreamObserver<smj.grpc.MotoristaResponse>) responseObserver);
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
          getGetViagemDetalhadaMethod(),
          io.grpc.stub.ServerCalls.asyncUnaryCall(
            new MethodHandlers<
              smj.grpc.ViagemRequest,
              smj.grpc.ViagemDetalhadaResponse>(
                service, METHODID_GET_VIAGEM_DETALHADA)))
        .addMethod(
          getGetAlunoMethod(),
          io.grpc.stub.ServerCalls.asyncUnaryCall(
            new MethodHandlers<
              smj.grpc.AlunoRequest,
              smj.grpc.AlunoResponse>(
                service, METHODID_GET_ALUNO)))
        .addMethod(
          getGetMotoristaMethod(),
          io.grpc.stub.ServerCalls.asyncUnaryCall(
            new MethodHandlers<
              smj.grpc.MotoristaRequest,
              smj.grpc.MotoristaResponse>(
                service, METHODID_GET_MOTORISTA)))
        .build();
  }

  private static abstract class ViagemServiceBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoFileDescriptorSupplier, io.grpc.protobuf.ProtoServiceDescriptorSupplier {
    ViagemServiceBaseDescriptorSupplier() {}

    @java.lang.Override
    public com.google.protobuf.Descriptors.FileDescriptor getFileDescriptor() {
      return smj.grpc.SmjProto.getDescriptor();
    }

    @java.lang.Override
    public com.google.protobuf.Descriptors.ServiceDescriptor getServiceDescriptor() {
      return getFileDescriptor().findServiceByName("ViagemService");
    }
  }

  private static final class ViagemServiceFileDescriptorSupplier
      extends ViagemServiceBaseDescriptorSupplier {
    ViagemServiceFileDescriptorSupplier() {}
  }

  private static final class ViagemServiceMethodDescriptorSupplier
      extends ViagemServiceBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoMethodDescriptorSupplier {
    private final java.lang.String methodName;

    ViagemServiceMethodDescriptorSupplier(java.lang.String methodName) {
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
      synchronized (ViagemServiceGrpc.class) {
        result = serviceDescriptor;
        if (result == null) {
          serviceDescriptor = result = io.grpc.ServiceDescriptor.newBuilder(SERVICE_NAME)
              .setSchemaDescriptor(new ViagemServiceFileDescriptorSupplier())
              .addMethod(getGetViagemDetalhadaMethod())
              .addMethod(getGetAlunoMethod())
              .addMethod(getGetMotoristaMethod())
              .build();
        }
      }
    }
    return result;
  }
}

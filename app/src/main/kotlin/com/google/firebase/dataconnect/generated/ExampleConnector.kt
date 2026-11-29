
@file:Suppress(
  "KotlinRedundantDiagnosticSuppress",
  "PropertyName",
  "MayBeConstant",
  "RedundantVisibilityModifier",
  "RedundantCompanionReference",
  "RemoveEmptyClassBody",
  "SpellCheckingInspection",
  "unused",
)

package com.google.firebase.dataconnect.generated

import com.google.firebase.dataconnect.getInstance as _fdcGetInstance
import kotlin.time.Duration.Companion.milliseconds as _milliseconds

public interface ExampleConnector : com.google.firebase.dataconnect.generated.GeneratedConnector<ExampleConnector> {
  override val dataConnect: com.google.firebase.dataconnect.FirebaseDataConnect

  
    public val createAlarm: CreateAlarmMutation
  
    public val createAlarmConfig: CreateAlarmConfigMutation
  
    public val createInventoryItem: CreateInventoryItemMutation
  
    public val createSecurityLogSystem: CreateSecurityLogSystemMutation
  
    public val createSecurityLogUser: CreateSecurityLogUserMutation
  
    public val createUser: CreateUserMutation
  
    public val deleteInventoryItem: DeleteInventoryItemMutation
  
    public val getAlarmByMac: GetAlarmByMacQuery
  
    public val getAlarmConfigs: GetAlarmConfigsQuery
  
    public val getUserByEmail: GetUserByEmailQuery
  
    public val listAlarms: ListAlarmsQuery
  
    public val listInventoryItems: ListInventoryItemsQuery
  
    public val listSecurityLogs: ListSecurityLogsQuery
  
    public val listUsers: ListUsersQuery
  
    public val updateAlarmConfig: UpdateAlarmConfigMutation
  
    public val updateAlarmStatus: UpdateAlarmStatusMutation
  
    public val updateInventoryQuantity: UpdateInventoryQuantityMutation
  
    public val updateUser: UpdateUserMutation
  

  public companion object {
    @Suppress("MemberVisibilityCanBePrivate")
    public val config: com.google.firebase.dataconnect.ConnectorConfig = com.google.firebase.dataconnect.ConnectorConfig(
      connector = "example",
      location = "us-east4",
      serviceId = "appseguridad-b2bdd-service",
    )

    public fun getInstance(
      dataConnect: com.google.firebase.dataconnect.FirebaseDataConnect
    ):ExampleConnector = synchronized(instances) {
      instances.getOrPut(dataConnect) {
        ExampleConnectorImpl(dataConnect)
      }
    }

    private val instances = java.util.WeakHashMap<com.google.firebase.dataconnect.FirebaseDataConnect, ExampleConnectorImpl>()

    
    public val defaultCacheSettings: com.google.firebase.dataconnect.CacheSettings =
      com.google.firebase.dataconnect.CacheSettings(
        
        
      )

    public val defaultDataConnectSettings: com.google.firebase.dataconnect.DataConnectSettings =
      com.google.firebase.dataconnect.DataConnectSettings(
        cacheSettings = defaultCacheSettings,
      )
    
  }
}

public val ExampleConnector.Companion.instance:ExampleConnector
  get() = getInstance(com.google.firebase.dataconnect.FirebaseDataConnect._fdcGetInstance(
    config, defaultDataConnectSettings
  ))

public fun ExampleConnector.Companion.getInstance(
  settings: com.google.firebase.dataconnect.DataConnectSettings = defaultDataConnectSettings
):ExampleConnector =
  getInstance(com.google.firebase.dataconnect.FirebaseDataConnect._fdcGetInstance(config, settings))

public fun ExampleConnector.Companion.getInstance(
  app: com.google.firebase.FirebaseApp,
  settings: com.google.firebase.dataconnect.DataConnectSettings = defaultDataConnectSettings
):ExampleConnector =
  getInstance(com.google.firebase.dataconnect.FirebaseDataConnect._fdcGetInstance(app, config, settings))

private class ExampleConnectorImpl(
  override val dataConnect: com.google.firebase.dataconnect.FirebaseDataConnect
) : ExampleConnector {
  
    override val createAlarm by lazy(LazyThreadSafetyMode.PUBLICATION) {
      CreateAlarmMutationImpl(this)
    }
  
    override val createAlarmConfig by lazy(LazyThreadSafetyMode.PUBLICATION) {
      CreateAlarmConfigMutationImpl(this)
    }
  
    override val createInventoryItem by lazy(LazyThreadSafetyMode.PUBLICATION) {
      CreateInventoryItemMutationImpl(this)
    }
  
    override val createSecurityLogSystem by lazy(LazyThreadSafetyMode.PUBLICATION) {
      CreateSecurityLogSystemMutationImpl(this)
    }
  
    override val createSecurityLogUser by lazy(LazyThreadSafetyMode.PUBLICATION) {
      CreateSecurityLogUserMutationImpl(this)
    }
  
    override val createUser by lazy(LazyThreadSafetyMode.PUBLICATION) {
      CreateUserMutationImpl(this)
    }
  
    override val deleteInventoryItem by lazy(LazyThreadSafetyMode.PUBLICATION) {
      DeleteInventoryItemMutationImpl(this)
    }
  
    override val getAlarmByMac by lazy(LazyThreadSafetyMode.PUBLICATION) {
      GetAlarmByMacQueryImpl(this)
    }
  
    override val getAlarmConfigs by lazy(LazyThreadSafetyMode.PUBLICATION) {
      GetAlarmConfigsQueryImpl(this)
    }
  
    override val getUserByEmail by lazy(LazyThreadSafetyMode.PUBLICATION) {
      GetUserByEmailQueryImpl(this)
    }
  
    override val listAlarms by lazy(LazyThreadSafetyMode.PUBLICATION) {
      ListAlarmsQueryImpl(this)
    }
  
    override val listInventoryItems by lazy(LazyThreadSafetyMode.PUBLICATION) {
      ListInventoryItemsQueryImpl(this)
    }
  
    override val listSecurityLogs by lazy(LazyThreadSafetyMode.PUBLICATION) {
      ListSecurityLogsQueryImpl(this)
    }
  
    override val listUsers by lazy(LazyThreadSafetyMode.PUBLICATION) {
      ListUsersQueryImpl(this)
    }
  
    override val updateAlarmConfig by lazy(LazyThreadSafetyMode.PUBLICATION) {
      UpdateAlarmConfigMutationImpl(this)
    }
  
    override val updateAlarmStatus by lazy(LazyThreadSafetyMode.PUBLICATION) {
      UpdateAlarmStatusMutationImpl(this)
    }
  
    override val updateInventoryQuantity by lazy(LazyThreadSafetyMode.PUBLICATION) {
      UpdateInventoryQuantityMutationImpl(this)
    }
  
    override val updateUser by lazy(LazyThreadSafetyMode.PUBLICATION) {
      UpdateUserMutationImpl(this)
    }
  

  @com.google.firebase.dataconnect.ExperimentalFirebaseDataConnect
  override fun operations(): List<com.google.firebase.dataconnect.generated.GeneratedOperation<ExampleConnector, *, *>> =
    queries() + mutations()

  @com.google.firebase.dataconnect.ExperimentalFirebaseDataConnect
  override fun mutations(): List<com.google.firebase.dataconnect.generated.GeneratedMutation<ExampleConnector, *, *>> =
    listOf(
      createAlarm,
        createAlarmConfig,
        createInventoryItem,
        createSecurityLogSystem,
        createSecurityLogUser,
        createUser,
        deleteInventoryItem,
        updateAlarmConfig,
        updateAlarmStatus,
        updateInventoryQuantity,
        updateUser,
        
    )

  @com.google.firebase.dataconnect.ExperimentalFirebaseDataConnect
  override fun queries(): List<com.google.firebase.dataconnect.generated.GeneratedQuery<ExampleConnector, *, *>> =
    listOf(
      getAlarmByMac,
        getAlarmConfigs,
        getUserByEmail,
        listAlarms,
        listInventoryItems,
        listSecurityLogs,
        listUsers,
        
    )

  @com.google.firebase.dataconnect.ExperimentalFirebaseDataConnect
  override fun copy(dataConnect: com.google.firebase.dataconnect.FirebaseDataConnect) =
    ExampleConnectorImpl(dataConnect)

  override fun equals(other: Any?): Boolean =
    other is ExampleConnectorImpl &&
    other.dataConnect == dataConnect

  override fun hashCode(): Int =
    java.util.Objects.hash(
      "ExampleConnectorImpl",
      dataConnect,
    )

  override fun toString(): String =
    "ExampleConnectorImpl(dataConnect=$dataConnect)"
}



private open class ExampleConnectorGeneratedQueryImpl<Data, Variables>(
  override val connector: ExampleConnector,
  override val operationName: String,
  override val dataDeserializer: kotlinx.serialization.DeserializationStrategy<Data>,
  override val variablesSerializer: kotlinx.serialization.SerializationStrategy<Variables>,
) : com.google.firebase.dataconnect.generated.GeneratedQuery<ExampleConnector, Data, Variables> {

  @com.google.firebase.dataconnect.ExperimentalFirebaseDataConnect
  override fun copy(
    connector: ExampleConnector,
    operationName: String,
    dataDeserializer: kotlinx.serialization.DeserializationStrategy<Data>,
    variablesSerializer: kotlinx.serialization.SerializationStrategy<Variables>,
  ) =
    ExampleConnectorGeneratedQueryImpl(
      connector, operationName, dataDeserializer, variablesSerializer
    )

  @com.google.firebase.dataconnect.ExperimentalFirebaseDataConnect
  override fun <NewVariables> withVariablesSerializer(
    variablesSerializer: kotlinx.serialization.SerializationStrategy<NewVariables>
  ) =
    ExampleConnectorGeneratedQueryImpl(
      connector, operationName, dataDeserializer, variablesSerializer
    )

  @com.google.firebase.dataconnect.ExperimentalFirebaseDataConnect
  override fun <NewData> withDataDeserializer(
    dataDeserializer: kotlinx.serialization.DeserializationStrategy<NewData>
  ) =
    ExampleConnectorGeneratedQueryImpl(
      connector, operationName, dataDeserializer, variablesSerializer
    )

  override fun equals(other: Any?): Boolean =
    other is ExampleConnectorGeneratedQueryImpl<*,*> &&
    other.connector == connector &&
    other.operationName == operationName &&
    other.dataDeserializer == dataDeserializer &&
    other.variablesSerializer == variablesSerializer

  override fun hashCode(): Int =
    java.util.Objects.hash(
      "ExampleConnectorGeneratedQueryImpl",
      connector, operationName, dataDeserializer, variablesSerializer
    )

  override fun toString(): String =
    "ExampleConnectorGeneratedQueryImpl(" +
    "operationName=$operationName, " +
    "dataDeserializer=$dataDeserializer, " +
    "variablesSerializer=$variablesSerializer, " +
    "connector=$connector)"
}

private open class ExampleConnectorGeneratedMutationImpl<Data, Variables>(
  override val connector: ExampleConnector,
  override val operationName: String,
  override val dataDeserializer: kotlinx.serialization.DeserializationStrategy<Data>,
  override val variablesSerializer: kotlinx.serialization.SerializationStrategy<Variables>,
) : com.google.firebase.dataconnect.generated.GeneratedMutation<ExampleConnector, Data, Variables> {

  @com.google.firebase.dataconnect.ExperimentalFirebaseDataConnect
  override fun copy(
    connector: ExampleConnector,
    operationName: String,
    dataDeserializer: kotlinx.serialization.DeserializationStrategy<Data>,
    variablesSerializer: kotlinx.serialization.SerializationStrategy<Variables>,
  ) =
    ExampleConnectorGeneratedMutationImpl(
      connector, operationName, dataDeserializer, variablesSerializer
    )

  @com.google.firebase.dataconnect.ExperimentalFirebaseDataConnect
  override fun <NewVariables> withVariablesSerializer(
    variablesSerializer: kotlinx.serialization.SerializationStrategy<NewVariables>
  ) =
    ExampleConnectorGeneratedMutationImpl(
      connector, operationName, dataDeserializer, variablesSerializer
    )

  @com.google.firebase.dataconnect.ExperimentalFirebaseDataConnect
  override fun <NewData> withDataDeserializer(
    dataDeserializer: kotlinx.serialization.DeserializationStrategy<NewData>
  ) =
    ExampleConnectorGeneratedMutationImpl(
      connector, operationName, dataDeserializer, variablesSerializer
    )

  override fun equals(other: Any?): Boolean =
    other is ExampleConnectorGeneratedMutationImpl<*,*> &&
    other.connector == connector &&
    other.operationName == operationName &&
    other.dataDeserializer == dataDeserializer &&
    other.variablesSerializer == variablesSerializer

  override fun hashCode(): Int =
    java.util.Objects.hash(
      "ExampleConnectorGeneratedMutationImpl",
      connector, operationName, dataDeserializer, variablesSerializer
    )

  override fun toString(): String =
    "ExampleConnectorGeneratedMutationImpl(" +
    "operationName=$operationName, " +
    "dataDeserializer=$dataDeserializer, " +
    "variablesSerializer=$variablesSerializer, " +
    "connector=$connector)"
}



private class CreateAlarmMutationImpl(
  connector: ExampleConnector
):
  CreateAlarmMutation,
  ExampleConnectorGeneratedMutationImpl<
      CreateAlarmMutation.Data,
      CreateAlarmMutation.Variables
  >(
    connector,
    CreateAlarmMutation.Companion.operationName,
    CreateAlarmMutation.Companion.dataDeserializer,
    CreateAlarmMutation.Companion.variablesSerializer,
  )


private class CreateAlarmConfigMutationImpl(
  connector: ExampleConnector
):
  CreateAlarmConfigMutation,
  ExampleConnectorGeneratedMutationImpl<
      CreateAlarmConfigMutation.Data,
      CreateAlarmConfigMutation.Variables
  >(
    connector,
    CreateAlarmConfigMutation.Companion.operationName,
    CreateAlarmConfigMutation.Companion.dataDeserializer,
    CreateAlarmConfigMutation.Companion.variablesSerializer,
  )


private class CreateInventoryItemMutationImpl(
  connector: ExampleConnector
):
  CreateInventoryItemMutation,
  ExampleConnectorGeneratedMutationImpl<
      CreateInventoryItemMutation.Data,
      CreateInventoryItemMutation.Variables
  >(
    connector,
    CreateInventoryItemMutation.Companion.operationName,
    CreateInventoryItemMutation.Companion.dataDeserializer,
    CreateInventoryItemMutation.Companion.variablesSerializer,
  )


private class CreateSecurityLogSystemMutationImpl(
  connector: ExampleConnector
):
  CreateSecurityLogSystemMutation,
  ExampleConnectorGeneratedMutationImpl<
      CreateSecurityLogSystemMutation.Data,
      CreateSecurityLogSystemMutation.Variables
  >(
    connector,
    CreateSecurityLogSystemMutation.Companion.operationName,
    CreateSecurityLogSystemMutation.Companion.dataDeserializer,
    CreateSecurityLogSystemMutation.Companion.variablesSerializer,
  )


private class CreateSecurityLogUserMutationImpl(
  connector: ExampleConnector
):
  CreateSecurityLogUserMutation,
  ExampleConnectorGeneratedMutationImpl<
      CreateSecurityLogUserMutation.Data,
      CreateSecurityLogUserMutation.Variables
  >(
    connector,
    CreateSecurityLogUserMutation.Companion.operationName,
    CreateSecurityLogUserMutation.Companion.dataDeserializer,
    CreateSecurityLogUserMutation.Companion.variablesSerializer,
  )


private class CreateUserMutationImpl(
  connector: ExampleConnector
):
  CreateUserMutation,
  ExampleConnectorGeneratedMutationImpl<
      CreateUserMutation.Data,
      CreateUserMutation.Variables
  >(
    connector,
    CreateUserMutation.Companion.operationName,
    CreateUserMutation.Companion.dataDeserializer,
    CreateUserMutation.Companion.variablesSerializer,
  )


private class DeleteInventoryItemMutationImpl(
  connector: ExampleConnector
):
  DeleteInventoryItemMutation,
  ExampleConnectorGeneratedMutationImpl<
      DeleteInventoryItemMutation.Data,
      DeleteInventoryItemMutation.Variables
  >(
    connector,
    DeleteInventoryItemMutation.Companion.operationName,
    DeleteInventoryItemMutation.Companion.dataDeserializer,
    DeleteInventoryItemMutation.Companion.variablesSerializer,
  )


private class GetAlarmByMacQueryImpl(
  connector: ExampleConnector
):
  GetAlarmByMacQuery,
  ExampleConnectorGeneratedQueryImpl<
      GetAlarmByMacQuery.Data,
      GetAlarmByMacQuery.Variables
  >(
    connector,
    GetAlarmByMacQuery.Companion.operationName,
    GetAlarmByMacQuery.Companion.dataDeserializer,
    GetAlarmByMacQuery.Companion.variablesSerializer,
  )


private class GetAlarmConfigsQueryImpl(
  connector: ExampleConnector
):
  GetAlarmConfigsQuery,
  ExampleConnectorGeneratedQueryImpl<
      GetAlarmConfigsQuery.Data,
      GetAlarmConfigsQuery.Variables
  >(
    connector,
    GetAlarmConfigsQuery.Companion.operationName,
    GetAlarmConfigsQuery.Companion.dataDeserializer,
    GetAlarmConfigsQuery.Companion.variablesSerializer,
  )


private class GetUserByEmailQueryImpl(
  connector: ExampleConnector
):
  GetUserByEmailQuery,
  ExampleConnectorGeneratedQueryImpl<
      GetUserByEmailQuery.Data,
      GetUserByEmailQuery.Variables
  >(
    connector,
    GetUserByEmailQuery.Companion.operationName,
    GetUserByEmailQuery.Companion.dataDeserializer,
    GetUserByEmailQuery.Companion.variablesSerializer,
  )


private class ListAlarmsQueryImpl(
  connector: ExampleConnector
):
  ListAlarmsQuery,
  ExampleConnectorGeneratedQueryImpl<
      ListAlarmsQuery.Data,
      Unit
  >(
    connector,
    ListAlarmsQuery.Companion.operationName,
    ListAlarmsQuery.Companion.dataDeserializer,
    ListAlarmsQuery.Companion.variablesSerializer,
  )


private class ListInventoryItemsQueryImpl(
  connector: ExampleConnector
):
  ListInventoryItemsQuery,
  ExampleConnectorGeneratedQueryImpl<
      ListInventoryItemsQuery.Data,
      Unit
  >(
    connector,
    ListInventoryItemsQuery.Companion.operationName,
    ListInventoryItemsQuery.Companion.dataDeserializer,
    ListInventoryItemsQuery.Companion.variablesSerializer,
  )


private class ListSecurityLogsQueryImpl(
  connector: ExampleConnector
):
  ListSecurityLogsQuery,
  ExampleConnectorGeneratedQueryImpl<
      ListSecurityLogsQuery.Data,
      Unit
  >(
    connector,
    ListSecurityLogsQuery.Companion.operationName,
    ListSecurityLogsQuery.Companion.dataDeserializer,
    ListSecurityLogsQuery.Companion.variablesSerializer,
  )


private class ListUsersQueryImpl(
  connector: ExampleConnector
):
  ListUsersQuery,
  ExampleConnectorGeneratedQueryImpl<
      ListUsersQuery.Data,
      Unit
  >(
    connector,
    ListUsersQuery.Companion.operationName,
    ListUsersQuery.Companion.dataDeserializer,
    ListUsersQuery.Companion.variablesSerializer,
  )


private class UpdateAlarmConfigMutationImpl(
  connector: ExampleConnector
):
  UpdateAlarmConfigMutation,
  ExampleConnectorGeneratedMutationImpl<
      UpdateAlarmConfigMutation.Data,
      UpdateAlarmConfigMutation.Variables
  >(
    connector,
    UpdateAlarmConfigMutation.Companion.operationName,
    UpdateAlarmConfigMutation.Companion.dataDeserializer,
    UpdateAlarmConfigMutation.Companion.variablesSerializer,
  )


private class UpdateAlarmStatusMutationImpl(
  connector: ExampleConnector
):
  UpdateAlarmStatusMutation,
  ExampleConnectorGeneratedMutationImpl<
      UpdateAlarmStatusMutation.Data,
      UpdateAlarmStatusMutation.Variables
  >(
    connector,
    UpdateAlarmStatusMutation.Companion.operationName,
    UpdateAlarmStatusMutation.Companion.dataDeserializer,
    UpdateAlarmStatusMutation.Companion.variablesSerializer,
  )


private class UpdateInventoryQuantityMutationImpl(
  connector: ExampleConnector
):
  UpdateInventoryQuantityMutation,
  ExampleConnectorGeneratedMutationImpl<
      UpdateInventoryQuantityMutation.Data,
      UpdateInventoryQuantityMutation.Variables
  >(
    connector,
    UpdateInventoryQuantityMutation.Companion.operationName,
    UpdateInventoryQuantityMutation.Companion.dataDeserializer,
    UpdateInventoryQuantityMutation.Companion.variablesSerializer,
  )


private class UpdateUserMutationImpl(
  connector: ExampleConnector
):
  UpdateUserMutation,
  ExampleConnectorGeneratedMutationImpl<
      UpdateUserMutation.Data,
      UpdateUserMutation.Variables
  >(
    connector,
    UpdateUserMutation.Companion.operationName,
    UpdateUserMutation.Companion.dataDeserializer,
    UpdateUserMutation.Companion.variablesSerializer,
  )



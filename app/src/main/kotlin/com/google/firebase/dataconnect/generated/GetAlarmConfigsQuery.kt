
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


import kotlinx.coroutines.flow.filterNotNull as _flow_filterNotNull
import kotlinx.coroutines.flow.map as _flow_map


public interface GetAlarmConfigsQuery :
    com.google.firebase.dataconnect.generated.GeneratedQuery<
      ExampleConnector,
      GetAlarmConfigsQuery.Data,
      GetAlarmConfigsQuery.Variables
    >
{
  
    @kotlinx.serialization.Serializable
  public data class Variables(
  
    val alarmId: @kotlinx.serialization.Serializable(with = com.google.firebase.dataconnect.serializers.UUIDSerializer::class) java.util.UUID,
  
  ) {
    
    
  }
  

  
    @kotlinx.serialization.Serializable
  public data class Data(
  
    val alarmConfigs: List<AlarmConfigsItem>,
  
  ) {
    
      
        @kotlinx.serialization.Serializable
  public data class AlarmConfigsItem(
  
    val id: @kotlinx.serialization.Serializable(with = com.google.firebase.dataconnect.serializers.UUIDSerializer::class) java.util.UUID,
  
    val alarmId: @kotlinx.serialization.Serializable(with = com.google.firebase.dataconnect.serializers.UUIDSerializer::class) java.util.UUID,
  
    val sensitivityLevel: Int,
  
    val soundMode: String,
  
  ) {
    
    
  }
      
    
    
  }
  

  public companion object {
    public val operationName: String = "GetAlarmConfigs"

    public val dataDeserializer: kotlinx.serialization.DeserializationStrategy<Data> =
      kotlinx.serialization.serializer()

    public val variablesSerializer: kotlinx.serialization.SerializationStrategy<Variables> =
      kotlinx.serialization.serializer()
  }
}

public fun GetAlarmConfigsQuery.ref(
  
    alarmId: java.util.UUID,

  
  
): com.google.firebase.dataconnect.QueryRef<
    GetAlarmConfigsQuery.Data,
    GetAlarmConfigsQuery.Variables
  > =
  ref(
    
      GetAlarmConfigsQuery.Variables(
        alarmId=alarmId,
  
      )
    
  )

public suspend fun GetAlarmConfigsQuery.execute(

  
    
      alarmId: java.util.UUID,
  fetchPolicy: com.google.firebase.dataconnect.QueryRef.FetchPolicy = com.google.firebase.dataconnect.QueryRef.FetchPolicy.PREFER_CACHE,
  

  ): com.google.firebase.dataconnect.QueryResult<
    GetAlarmConfigsQuery.Data,
    GetAlarmConfigsQuery.Variables
  > =
  ref(
    
      alarmId=alarmId,
  
    
  ).execute(fetchPolicy = fetchPolicy)


  public fun GetAlarmConfigsQuery.flow(
    
      alarmId: java.util.UUID,

  
    
    ): kotlinx.coroutines.flow.Flow<GetAlarmConfigsQuery.Data> =
    ref(
        
          alarmId=alarmId,
  
        
      ).subscribe()
      .flow
      ._flow_map { querySubscriptionResult -> querySubscriptionResult.result.getOrNull() }
      ._flow_filterNotNull()
      ._flow_map { it.data }


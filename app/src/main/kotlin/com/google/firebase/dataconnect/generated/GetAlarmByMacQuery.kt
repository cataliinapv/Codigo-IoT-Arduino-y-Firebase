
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


public interface GetAlarmByMacQuery :
    com.google.firebase.dataconnect.generated.GeneratedQuery<
      ExampleConnector,
      GetAlarmByMacQuery.Data,
      GetAlarmByMacQuery.Variables
    >
{
  
    @kotlinx.serialization.Serializable
  public data class Variables(
  
    val macAddress: String,
  
  ) {
    
    
  }
  

  
    @kotlinx.serialization.Serializable
  public data class Data(
  
    val alarms: List<AlarmsItem>,
  
  ) {
    
      
        @kotlinx.serialization.Serializable
  public data class AlarmsItem(
  
    val id: @kotlinx.serialization.Serializable(with = com.google.firebase.dataconnect.serializers.UUIDSerializer::class) java.util.UUID,
  
    val status: String,
  
    val macAddress: String,
  
    val name: String?,
  
    val lastSync: @kotlinx.serialization.Serializable(with = com.google.firebase.dataconnect.serializers.TimestampSerializer::class) com.google.firebase.Timestamp?,
  
  ) {
    
    
  }
      
    
    
  }
  

  public companion object {
    public val operationName: String = "GetAlarmByMac"

    public val dataDeserializer: kotlinx.serialization.DeserializationStrategy<Data> =
      kotlinx.serialization.serializer()

    public val variablesSerializer: kotlinx.serialization.SerializationStrategy<Variables> =
      kotlinx.serialization.serializer()
  }
}

public fun GetAlarmByMacQuery.ref(
  
    macAddress: String,

  
  
): com.google.firebase.dataconnect.QueryRef<
    GetAlarmByMacQuery.Data,
    GetAlarmByMacQuery.Variables
  > =
  ref(
    
      GetAlarmByMacQuery.Variables(
        macAddress=macAddress,
  
      )
    
  )

public suspend fun GetAlarmByMacQuery.execute(

  
    
      macAddress: String,
  fetchPolicy: com.google.firebase.dataconnect.QueryRef.FetchPolicy = com.google.firebase.dataconnect.QueryRef.FetchPolicy.PREFER_CACHE,
  

  ): com.google.firebase.dataconnect.QueryResult<
    GetAlarmByMacQuery.Data,
    GetAlarmByMacQuery.Variables
  > =
  ref(
    
      macAddress=macAddress,
  
    
  ).execute(fetchPolicy = fetchPolicy)


  public fun GetAlarmByMacQuery.flow(
    
      macAddress: String,

  
    
    ): kotlinx.coroutines.flow.Flow<GetAlarmByMacQuery.Data> =
    ref(
        
          macAddress=macAddress,
  
        
      ).subscribe()
      .flow
      ._flow_map { querySubscriptionResult -> querySubscriptionResult.result.getOrNull() }
      ._flow_filterNotNull()
      ._flow_map { it.data }


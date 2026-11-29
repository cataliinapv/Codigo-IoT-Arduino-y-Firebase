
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



public interface UpdateAlarmStatusMutation :
    com.google.firebase.dataconnect.generated.GeneratedMutation<
      ExampleConnector,
      UpdateAlarmStatusMutation.Data,
      UpdateAlarmStatusMutation.Variables
    >
{
  
    @kotlinx.serialization.Serializable
  public data class Variables(
  
    val id: @kotlinx.serialization.Serializable(with = com.google.firebase.dataconnect.serializers.UUIDSerializer::class) java.util.UUID,
  
    val status: String,
  
    val lastSync: @kotlinx.serialization.Serializable(with = com.google.firebase.dataconnect.serializers.TimestampSerializer::class) com.google.firebase.Timestamp,
  
  ) {
    
    
  }
  

  
    @kotlinx.serialization.Serializable
  public data class Data(
  
    val alarm_update: AlarmKey?,
  
  ) {
    
    
  }
  

  public companion object {
    public val operationName: String = "UpdateAlarmStatus"

    public val dataDeserializer: kotlinx.serialization.DeserializationStrategy<Data> =
      kotlinx.serialization.serializer()

    public val variablesSerializer: kotlinx.serialization.SerializationStrategy<Variables> =
      kotlinx.serialization.serializer()
  }
}

public fun UpdateAlarmStatusMutation.ref(
  
    id: java.util.UUID,status: String,lastSync: com.google.firebase.Timestamp,

  
  
): com.google.firebase.dataconnect.MutationRef<
    UpdateAlarmStatusMutation.Data,
    UpdateAlarmStatusMutation.Variables
  > =
  ref(
    
      UpdateAlarmStatusMutation.Variables(
        id=id,status=status,lastSync=lastSync,
  
      )
    
  )

public suspend fun UpdateAlarmStatusMutation.execute(

  
    
      id: java.util.UUID,status: String,lastSync: com.google.firebase.Timestamp,

  

  ): com.google.firebase.dataconnect.MutationResult<
    UpdateAlarmStatusMutation.Data,
    UpdateAlarmStatusMutation.Variables
  > =
  ref(
    
      id=id,status=status,lastSync=lastSync,
  
    
  ).execute()



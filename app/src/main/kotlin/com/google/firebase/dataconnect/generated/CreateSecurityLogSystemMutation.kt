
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



public interface CreateSecurityLogSystemMutation :
    com.google.firebase.dataconnect.generated.GeneratedMutation<
      ExampleConnector,
      CreateSecurityLogSystemMutation.Data,
      CreateSecurityLogSystemMutation.Variables
    >
{
  
    @kotlinx.serialization.Serializable
  public data class Variables(
  
    val eventType: String,
  
    val alarmId: @kotlinx.serialization.Serializable(with = com.google.firebase.dataconnect.serializers.UUIDSerializer::class) java.util.UUID,
  
    val timestamp: @kotlinx.serialization.Serializable(with = com.google.firebase.dataconnect.serializers.TimestampSerializer::class) com.google.firebase.Timestamp,
  
  ) {
    
    
  }
  

  
    @kotlinx.serialization.Serializable
  public data class Data(
  
    val securityLog_insert: SecurityLogKey,
  
  ) {
    
    
  }
  

  public companion object {
    public val operationName: String = "CreateSecurityLogSystem"

    public val dataDeserializer: kotlinx.serialization.DeserializationStrategy<Data> =
      kotlinx.serialization.serializer()

    public val variablesSerializer: kotlinx.serialization.SerializationStrategy<Variables> =
      kotlinx.serialization.serializer()
  }
}

public fun CreateSecurityLogSystemMutation.ref(
  
    eventType: String,alarmId: java.util.UUID,timestamp: com.google.firebase.Timestamp,

  
  
): com.google.firebase.dataconnect.MutationRef<
    CreateSecurityLogSystemMutation.Data,
    CreateSecurityLogSystemMutation.Variables
  > =
  ref(
    
      CreateSecurityLogSystemMutation.Variables(
        eventType=eventType,alarmId=alarmId,timestamp=timestamp,
  
      )
    
  )

public suspend fun CreateSecurityLogSystemMutation.execute(

  
    
      eventType: String,alarmId: java.util.UUID,timestamp: com.google.firebase.Timestamp,

  

  ): com.google.firebase.dataconnect.MutationResult<
    CreateSecurityLogSystemMutation.Data,
    CreateSecurityLogSystemMutation.Variables
  > =
  ref(
    
      eventType=eventType,alarmId=alarmId,timestamp=timestamp,
  
    
  ).execute()



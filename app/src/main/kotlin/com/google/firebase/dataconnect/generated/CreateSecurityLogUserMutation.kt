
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



public interface CreateSecurityLogUserMutation :
    com.google.firebase.dataconnect.generated.GeneratedMutation<
      ExampleConnector,
      CreateSecurityLogUserMutation.Data,
      CreateSecurityLogUserMutation.Variables
    >
{
  
    @kotlinx.serialization.Serializable
  public data class Variables(
  
    val eventType: String,
  
    val alarmId: @kotlinx.serialization.Serializable(with = com.google.firebase.dataconnect.serializers.UUIDSerializer::class) java.util.UUID,
  
    val userId: @kotlinx.serialization.Serializable(with = com.google.firebase.dataconnect.serializers.UUIDSerializer::class) java.util.UUID,
  
    val timestamp: @kotlinx.serialization.Serializable(with = com.google.firebase.dataconnect.serializers.TimestampSerializer::class) com.google.firebase.Timestamp,
  
  ) {
    
    
  }
  

  
    @kotlinx.serialization.Serializable
  public data class Data(
  
    val securityLog_insert: SecurityLogKey,
  
  ) {
    
    
  }
  

  public companion object {
    public val operationName: String = "CreateSecurityLogUser"

    public val dataDeserializer: kotlinx.serialization.DeserializationStrategy<Data> =
      kotlinx.serialization.serializer()

    public val variablesSerializer: kotlinx.serialization.SerializationStrategy<Variables> =
      kotlinx.serialization.serializer()
  }
}

public fun CreateSecurityLogUserMutation.ref(
  
    eventType: String,alarmId: java.util.UUID,userId: java.util.UUID,timestamp: com.google.firebase.Timestamp,

  
  
): com.google.firebase.dataconnect.MutationRef<
    CreateSecurityLogUserMutation.Data,
    CreateSecurityLogUserMutation.Variables
  > =
  ref(
    
      CreateSecurityLogUserMutation.Variables(
        eventType=eventType,alarmId=alarmId,userId=userId,timestamp=timestamp,
  
      )
    
  )

public suspend fun CreateSecurityLogUserMutation.execute(

  
    
      eventType: String,alarmId: java.util.UUID,userId: java.util.UUID,timestamp: com.google.firebase.Timestamp,

  

  ): com.google.firebase.dataconnect.MutationResult<
    CreateSecurityLogUserMutation.Data,
    CreateSecurityLogUserMutation.Variables
  > =
  ref(
    
      eventType=eventType,alarmId=alarmId,userId=userId,timestamp=timestamp,
  
    
  ).execute()



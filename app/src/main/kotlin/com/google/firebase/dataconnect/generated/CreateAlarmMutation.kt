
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



public interface CreateAlarmMutation :
    com.google.firebase.dataconnect.generated.GeneratedMutation<
      ExampleConnector,
      CreateAlarmMutation.Data,
      CreateAlarmMutation.Variables
    >
{
  
    @kotlinx.serialization.Serializable
  public data class Variables(
  
    val status: String,
  
    val macAddress: String,
  
    val name: String,
  
    val lastSync: @kotlinx.serialization.Serializable(with = com.google.firebase.dataconnect.serializers.TimestampSerializer::class) com.google.firebase.Timestamp,
  
  ) {
    
    
  }
  

  
    @kotlinx.serialization.Serializable
  public data class Data(
  
    val alarm_insert: AlarmKey,
  
  ) {
    
    
  }
  

  public companion object {
    public val operationName: String = "CreateAlarm"

    public val dataDeserializer: kotlinx.serialization.DeserializationStrategy<Data> =
      kotlinx.serialization.serializer()

    public val variablesSerializer: kotlinx.serialization.SerializationStrategy<Variables> =
      kotlinx.serialization.serializer()
  }
}

public fun CreateAlarmMutation.ref(
  
    status: String,macAddress: String,name: String,lastSync: com.google.firebase.Timestamp,

  
  
): com.google.firebase.dataconnect.MutationRef<
    CreateAlarmMutation.Data,
    CreateAlarmMutation.Variables
  > =
  ref(
    
      CreateAlarmMutation.Variables(
        status=status,macAddress=macAddress,name=name,lastSync=lastSync,
  
      )
    
  )

public suspend fun CreateAlarmMutation.execute(

  
    
      status: String,macAddress: String,name: String,lastSync: com.google.firebase.Timestamp,

  

  ): com.google.firebase.dataconnect.MutationResult<
    CreateAlarmMutation.Data,
    CreateAlarmMutation.Variables
  > =
  ref(
    
      status=status,macAddress=macAddress,name=name,lastSync=lastSync,
  
    
  ).execute()



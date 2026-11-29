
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



public interface CreateAlarmConfigMutation :
    com.google.firebase.dataconnect.generated.GeneratedMutation<
      ExampleConnector,
      CreateAlarmConfigMutation.Data,
      CreateAlarmConfigMutation.Variables
    >
{
  
    @kotlinx.serialization.Serializable
  public data class Variables(
  
    val alarmId: @kotlinx.serialization.Serializable(with = com.google.firebase.dataconnect.serializers.UUIDSerializer::class) java.util.UUID,
  
    val sensitivityLevel: Int,
  
    val soundMode: String,
  
  ) {
    
    
  }
  

  
    @kotlinx.serialization.Serializable
  public data class Data(
  
    val alarmConfig_insert: AlarmConfigKey,
  
  ) {
    
    
  }
  

  public companion object {
    public val operationName: String = "CreateAlarmConfig"

    public val dataDeserializer: kotlinx.serialization.DeserializationStrategy<Data> =
      kotlinx.serialization.serializer()

    public val variablesSerializer: kotlinx.serialization.SerializationStrategy<Variables> =
      kotlinx.serialization.serializer()
  }
}

public fun CreateAlarmConfigMutation.ref(
  
    alarmId: java.util.UUID,sensitivityLevel: Int,soundMode: String,

  
  
): com.google.firebase.dataconnect.MutationRef<
    CreateAlarmConfigMutation.Data,
    CreateAlarmConfigMutation.Variables
  > =
  ref(
    
      CreateAlarmConfigMutation.Variables(
        alarmId=alarmId,sensitivityLevel=sensitivityLevel,soundMode=soundMode,
  
      )
    
  )

public suspend fun CreateAlarmConfigMutation.execute(

  
    
      alarmId: java.util.UUID,sensitivityLevel: Int,soundMode: String,

  

  ): com.google.firebase.dataconnect.MutationResult<
    CreateAlarmConfigMutation.Data,
    CreateAlarmConfigMutation.Variables
  > =
  ref(
    
      alarmId=alarmId,sensitivityLevel=sensitivityLevel,soundMode=soundMode,
  
    
  ).execute()



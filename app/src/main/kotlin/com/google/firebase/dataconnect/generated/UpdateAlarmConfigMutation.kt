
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



public interface UpdateAlarmConfigMutation :
    com.google.firebase.dataconnect.generated.GeneratedMutation<
      ExampleConnector,
      UpdateAlarmConfigMutation.Data,
      UpdateAlarmConfigMutation.Variables
    >
{
  
    @kotlinx.serialization.Serializable
  public data class Variables(
  
    val id: @kotlinx.serialization.Serializable(with = com.google.firebase.dataconnect.serializers.UUIDSerializer::class) java.util.UUID,
  
    val sensitivityLevel: Int,
  
    val soundMode: String,
  
  ) {
    
    
  }
  

  
    @kotlinx.serialization.Serializable
  public data class Data(
  
    val alarmConfig_update: AlarmConfigKey?,
  
  ) {
    
    
  }
  

  public companion object {
    public val operationName: String = "UpdateAlarmConfig"

    public val dataDeserializer: kotlinx.serialization.DeserializationStrategy<Data> =
      kotlinx.serialization.serializer()

    public val variablesSerializer: kotlinx.serialization.SerializationStrategy<Variables> =
      kotlinx.serialization.serializer()
  }
}

public fun UpdateAlarmConfigMutation.ref(
  
    id: java.util.UUID,sensitivityLevel: Int,soundMode: String,

  
  
): com.google.firebase.dataconnect.MutationRef<
    UpdateAlarmConfigMutation.Data,
    UpdateAlarmConfigMutation.Variables
  > =
  ref(
    
      UpdateAlarmConfigMutation.Variables(
        id=id,sensitivityLevel=sensitivityLevel,soundMode=soundMode,
  
      )
    
  )

public suspend fun UpdateAlarmConfigMutation.execute(

  
    
      id: java.util.UUID,sensitivityLevel: Int,soundMode: String,

  

  ): com.google.firebase.dataconnect.MutationResult<
    UpdateAlarmConfigMutation.Data,
    UpdateAlarmConfigMutation.Variables
  > =
  ref(
    
      id=id,sensitivityLevel=sensitivityLevel,soundMode=soundMode,
  
    
  ).execute()



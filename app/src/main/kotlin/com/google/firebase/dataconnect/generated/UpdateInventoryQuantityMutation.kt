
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



public interface UpdateInventoryQuantityMutation :
    com.google.firebase.dataconnect.generated.GeneratedMutation<
      ExampleConnector,
      UpdateInventoryQuantityMutation.Data,
      UpdateInventoryQuantityMutation.Variables
    >
{
  
    @kotlinx.serialization.Serializable
  public data class Variables(
  
    val id: @kotlinx.serialization.Serializable(with = com.google.firebase.dataconnect.serializers.UUIDSerializer::class) java.util.UUID,
  
    val quantity: Int,
  
  ) {
    
    
  }
  

  
    @kotlinx.serialization.Serializable
  public data class Data(
  
    val inventoryItem_update: InventoryItemKey?,
  
  ) {
    
    
  }
  

  public companion object {
    public val operationName: String = "UpdateInventoryQuantity"

    public val dataDeserializer: kotlinx.serialization.DeserializationStrategy<Data> =
      kotlinx.serialization.serializer()

    public val variablesSerializer: kotlinx.serialization.SerializationStrategy<Variables> =
      kotlinx.serialization.serializer()
  }
}

public fun UpdateInventoryQuantityMutation.ref(
  
    id: java.util.UUID,quantity: Int,

  
  
): com.google.firebase.dataconnect.MutationRef<
    UpdateInventoryQuantityMutation.Data,
    UpdateInventoryQuantityMutation.Variables
  > =
  ref(
    
      UpdateInventoryQuantityMutation.Variables(
        id=id,quantity=quantity,
  
      )
    
  )

public suspend fun UpdateInventoryQuantityMutation.execute(

  
    
      id: java.util.UUID,quantity: Int,

  

  ): com.google.firebase.dataconnect.MutationResult<
    UpdateInventoryQuantityMutation.Data,
    UpdateInventoryQuantityMutation.Variables
  > =
  ref(
    
      id=id,quantity=quantity,
  
    
  ).execute()



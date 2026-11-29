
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



public interface DeleteInventoryItemMutation :
    com.google.firebase.dataconnect.generated.GeneratedMutation<
      ExampleConnector,
      DeleteInventoryItemMutation.Data,
      DeleteInventoryItemMutation.Variables
    >
{
  
    @kotlinx.serialization.Serializable
  public data class Variables(
  
    val id: @kotlinx.serialization.Serializable(with = com.google.firebase.dataconnect.serializers.UUIDSerializer::class) java.util.UUID,
  
  ) {
    
    
  }
  

  
    @kotlinx.serialization.Serializable
  public data class Data(
  
    val inventoryItem_delete: InventoryItemKey?,
  
  ) {
    
    
  }
  

  public companion object {
    public val operationName: String = "DeleteInventoryItem"

    public val dataDeserializer: kotlinx.serialization.DeserializationStrategy<Data> =
      kotlinx.serialization.serializer()

    public val variablesSerializer: kotlinx.serialization.SerializationStrategy<Variables> =
      kotlinx.serialization.serializer()
  }
}

public fun DeleteInventoryItemMutation.ref(
  
    id: java.util.UUID,

  
  
): com.google.firebase.dataconnect.MutationRef<
    DeleteInventoryItemMutation.Data,
    DeleteInventoryItemMutation.Variables
  > =
  ref(
    
      DeleteInventoryItemMutation.Variables(
        id=id,
  
      )
    
  )

public suspend fun DeleteInventoryItemMutation.execute(

  
    
      id: java.util.UUID,

  

  ): com.google.firebase.dataconnect.MutationResult<
    DeleteInventoryItemMutation.Data,
    DeleteInventoryItemMutation.Variables
  > =
  ref(
    
      id=id,
  
    
  ).execute()



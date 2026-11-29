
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



public interface CreateInventoryItemMutation :
    com.google.firebase.dataconnect.generated.GeneratedMutation<
      ExampleConnector,
      CreateInventoryItemMutation.Data,
      CreateInventoryItemMutation.Variables
    >
{
  
    @kotlinx.serialization.Serializable
  public data class Variables(
  
    val itemName: String,
  
    val ownerId: @kotlinx.serialization.Serializable(with = com.google.firebase.dataconnect.serializers.UUIDSerializer::class) java.util.UUID,
  
    val quantity: Int,
  
    val description: String,
  
    val location: String,
  
  ) {
    
    
  }
  

  
    @kotlinx.serialization.Serializable
  public data class Data(
  
    val inventoryItem_insert: InventoryItemKey,
  
  ) {
    
    
  }
  

  public companion object {
    public val operationName: String = "CreateInventoryItem"

    public val dataDeserializer: kotlinx.serialization.DeserializationStrategy<Data> =
      kotlinx.serialization.serializer()

    public val variablesSerializer: kotlinx.serialization.SerializationStrategy<Variables> =
      kotlinx.serialization.serializer()
  }
}

public fun CreateInventoryItemMutation.ref(
  
    itemName: String,ownerId: java.util.UUID,quantity: Int,description: String,location: String,

  
  
): com.google.firebase.dataconnect.MutationRef<
    CreateInventoryItemMutation.Data,
    CreateInventoryItemMutation.Variables
  > =
  ref(
    
      CreateInventoryItemMutation.Variables(
        itemName=itemName,ownerId=ownerId,quantity=quantity,description=description,location=location,
  
      )
    
  )

public suspend fun CreateInventoryItemMutation.execute(

  
    
      itemName: String,ownerId: java.util.UUID,quantity: Int,description: String,location: String,

  

  ): com.google.firebase.dataconnect.MutationResult<
    CreateInventoryItemMutation.Data,
    CreateInventoryItemMutation.Variables
  > =
  ref(
    
      itemName=itemName,ownerId=ownerId,quantity=quantity,description=description,location=location,
  
    
  ).execute()



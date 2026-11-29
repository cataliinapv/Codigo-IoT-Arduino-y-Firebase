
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



public interface UpdateUserMutation :
    com.google.firebase.dataconnect.generated.GeneratedMutation<
      ExampleConnector,
      UpdateUserMutation.Data,
      UpdateUserMutation.Variables
    >
{
  
    @kotlinx.serialization.Serializable
  public data class Variables(
  
    val id: @kotlinx.serialization.Serializable(with = com.google.firebase.dataconnect.serializers.UUIDSerializer::class) java.util.UUID,
  
    val role: com.google.firebase.dataconnect.OptionalVariable<String?>,
  
    val displayName: com.google.firebase.dataconnect.OptionalVariable<String?>,
  
  ) {
    
    
      
      @kotlin.DslMarker public annotation class BuilderDsl

      
      @BuilderDsl
      public interface Builder {
        public var id: java.util.UUID
        public var role: String?
        public var displayName: String?
        
      }

      public companion object {
        
        @Suppress("NAME_SHADOWING")
        public fun build(
          id: java.util.UUID,
          block_: Builder.() -> Unit
        ): Variables {
          var id= id
            var role: com.google.firebase.dataconnect.OptionalVariable<String?> =
                com.google.firebase.dataconnect.OptionalVariable.Undefined
            var displayName: com.google.firebase.dataconnect.OptionalVariable<String?> =
                com.google.firebase.dataconnect.OptionalVariable.Undefined
            

          return object : Builder {
            override var id: java.util.UUID
              get() = throw UnsupportedOperationException("getting builder values is not supported")
              set(value_) { id = value_ }
              
            override var role: String?
              get() = throw UnsupportedOperationException("getting builder values is not supported")
              set(value_) { role = com.google.firebase.dataconnect.OptionalVariable.Value(value_) }
              
            override var displayName: String?
              get() = throw UnsupportedOperationException("getting builder values is not supported")
              set(value_) { displayName = com.google.firebase.dataconnect.OptionalVariable.Value(value_) }
              
            
          }.apply(block_)
          .let {
            Variables(
              id=id,role=role,displayName=displayName,
            )
          }
        }
      }
    
  }
  

  
    @kotlinx.serialization.Serializable
  public data class Data(
  
    val user_update: UserKey?,
  
  ) {
    
    
  }
  

  public companion object {
    public val operationName: String = "UpdateUser"

    public val dataDeserializer: kotlinx.serialization.DeserializationStrategy<Data> =
      kotlinx.serialization.serializer()

    public val variablesSerializer: kotlinx.serialization.SerializationStrategy<Variables> =
      kotlinx.serialization.serializer()
  }
}

public fun UpdateUserMutation.ref(
  
    id: java.util.UUID,

  
    block_: UpdateUserMutation.Variables.Builder.() -> Unit = {}
  
): com.google.firebase.dataconnect.MutationRef<
    UpdateUserMutation.Data,
    UpdateUserMutation.Variables
  > =
  ref(
    
      UpdateUserMutation.Variables.build(
        id=id,
  
    block_
      )
    
  )

public suspend fun UpdateUserMutation.execute(

  
    
      id: java.util.UUID,

  
    block_: UpdateUserMutation.Variables.Builder.() -> Unit = {}

  ): com.google.firebase.dataconnect.MutationResult<
    UpdateUserMutation.Data,
    UpdateUserMutation.Variables
  > =
  ref(
    
      id=id,
  
    block_
    
  ).execute()



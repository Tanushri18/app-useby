package io.github.tanushri18.useby.data

import java.io.IOException
import javax.inject.Inject
import kotlinx.serialization.SerializationException
import retrofit2.HttpException

sealed interface LookupResult {
    data class Found(val product: Product) : LookupResult
    data object NotFound : LookupResult
    data object Failed : LookupResult
}

class ProductRepository @Inject constructor(
    private val api: OpenFoodFactsApi,
    private val dao: ProductDao,
) {
    suspend fun saved(barcode: String): Product? = dao.get(barcode)

    /** Uses the saved copy when there is one, so known products also work offline. */
    suspend fun lookUp(barcode: String): LookupResult {
        dao.get(barcode)?.let { return LookupResult.Found(it) }
        return try {
            val product = api.product(barcode).product?.toProduct(barcode)
                ?: return LookupResult.NotFound
            dao.save(product)
            LookupResult.Found(product)
        } catch (e: HttpException) {
            if (e.code() == 404) LookupResult.NotFound else LookupResult.Failed
        } catch (_: IOException) {
            LookupResult.Failed
        } catch (_: SerializationException) {
            LookupResult.Failed
        }
    }
}

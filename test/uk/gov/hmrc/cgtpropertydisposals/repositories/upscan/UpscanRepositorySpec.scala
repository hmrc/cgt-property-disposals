/*
 * Copyright 2023 HM Revenue & Customs
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package uk.gov.hmrc.cgtpropertydisposals.repositories.upscan

import com.typesafe.config.ConfigFactory
import org.mongodb.scala.SingleObservableFuture
import org.mongodb.scala.model.Filters
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec
import play.api.Configuration
import play.api.test.Helpers.*
import uk.gov.hmrc.cgtpropertydisposals.models.Error
import uk.gov.hmrc.cgtpropertydisposals.models.generators.Generators.*
import uk.gov.hmrc.cgtpropertydisposals.models.generators.UpscanGen.upscanUploadGen
import uk.gov.hmrc.cgtpropertydisposals.models.upscan.{UploadReference, UpscanUpload, UpscanUploadWrapper}
import uk.gov.hmrc.cgtpropertydisposals.repositories.CurrentInstant
import uk.gov.hmrc.mongo.test.CleanMongoCollectionSupport

import java.time.{Clock, Instant, LocalDateTime, ZoneOffset}
import java.time.temporal.ChronoUnit
import scala.concurrent.ExecutionContext.Implicits.global

class UpscanRepositorySpec extends AnyWordSpec with Matchers with CleanMongoCollectionSupport {

  override def beforeEach(): Unit =
    await(repository.collection.deleteMany(Filters.empty()).toFuture())

  val config: Configuration = Configuration(
    ConfigFactory.parseString(
      """
        | mongodb.upscan.expiry-time = 20seconds
        |""".stripMargin
    )
  )

  val stagedInstant: Instant = Instant.now().plusSeconds(3600).truncatedTo(ChronoUnit.MILLIS)

  val currentInstant: CurrentInstant = new CurrentInstant {
    override def currentInstant(): Instant = stagedInstant
  }

  val repository = new DefaultUpscanRepository(mongoComponent, config, currentInstant)

  val ggCredId = "ggCredId"

  "Upscan Repository" when {
    "inserting" should {
      "insert a new upscan upload document" in {
        val upscanUpload = sample[UpscanUpload].copy(uploadedOn = LocalDateTime.now(Clock.systemUTC()))
        await(repository.insert(upscanUpload, ggCredId).value) shouldBe Right(())
      }
    }

    "updating an upscan upload document" should {
      "update an existing upscan upload document" in {

        val upscanUpload = sample[UpscanUpload].copy(uploadedOn = LocalDateTime.now(Clock.systemUTC()))

        await(repository.insert(upscanUpload, ggCredId).value) shouldBe Right(())

        val newUpscanUpload = sample[UpscanUpload].copy(
          uploadReference = UploadReference(s"${upscanUpload.uploadReference.value}-2"),
          uploadedOn = LocalDateTime.ofInstant(stagedInstant, ZoneOffset.UTC)
        )
        val upscanUploadNew = UpscanUploadWrapper(
          id = upscanUpload.uploadReference.value,
          ggCredId = Some(ggCredId),
          upscan = newUpscanUpload,
          lastUpdated = stagedInstant
        )

        await(
          repository
            .update(
              upscanUpload.uploadReference,
              newUpscanUpload
            )
            .value
        ) shouldBe Right(())

        await(
          repository
            .select(upscanUpload.uploadReference)
            .value
        ) shouldBe Right(Some(upscanUploadNew))
      }
    }

    "selecting upscan upload documents" should {
      "select an upscan upload document if it exists" in {

        val upscanUpload  = sample[UpscanUpload].copy(uploadReference = UploadReference("select-upload-1"))
        val upscanUpload2 = sample[UpscanUpload].copy(uploadReference = UploadReference("select-upload-2"))

        val upscanUploadWrapper = UpscanUploadWrapper(
          id = upscanUpload.uploadReference.value,
          ggCredId = Some(ggCredId),
          upscan = upscanUpload,
          lastUpdated = stagedInstant
        )

        val upscanUploadWrapper2 = UpscanUploadWrapper(
          id = upscanUpload2.uploadReference.value,
          ggCredId = Some(ggCredId),
          upscan = upscanUpload2,
          lastUpdated = stagedInstant
        )

        await(repository.insert(upscanUpload, ggCredId).value)  shouldBe Right(())
        await(repository.insert(upscanUpload2, ggCredId).value) shouldBe Right(())

        val ref = upscanUpload.uploadReference

        val result = await(
          repository
            .select(ref)
            .value
        )

        result shouldBe Right(Some(upscanUploadWrapper))

        await(repository.selectAll(List(upscanUpload.uploadReference, upscanUpload2.uploadReference)).value)
          .map(_.toSet) shouldBe Right(
          Set(upscanUploadWrapper, upscanUploadWrapper2)
        )
      }
    }

    "ggCredIdCounter" should {
      "should return counter where ggCredID is not set" in {

        val upscanUpload         = sample[UpscanUpload]
        val upscanUploadWrapper1 = UpscanUploadWrapper("with-ggCredId", Some(ggCredId), upscanUpload, stagedInstant)
        val upscanUploadWrapper2 = UpscanUploadWrapper("without-ggCredId-1", None, upscanUpload, stagedInstant)
        val upscanUploadWrapper3 = UpscanUploadWrapper("without-ggCredId-2", None, upscanUpload, stagedInstant)

        await(repository.collection.insertOne(upscanUploadWrapper1).toFuture())
        await(repository.collection.insertOne(upscanUploadWrapper2).toFuture())
        await(repository.collection.insertOne(upscanUploadWrapper3).toFuture())

        await(repository.ggCredIdCounter().value) shouldBe Right(2)
      }
    }
  }
}

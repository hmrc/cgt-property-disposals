/*
 * Copyright 2026 HM Revenue & Customs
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

package uk.gov.hmrc.cgtpropertydisposals.models.address

import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec
import play.api.libs.json.{JsSuccess, Json}
class CountrySpec extends AnyWordSpec with Matchers {

  "Country JSON format" should {

    "accept a country code with 2 characters" in {
      val json = Json.obj("code" -> "IN")
      json.validate[Country] shouldBe JsSuccess(Country("IN"))
    }

    "reject a country code with 1 character" in {
      val json = Json.obj("code" -> "G")
      json.validate[Country].isError shouldBe true
    }

    "reject a country code with more than 2 characters" in {
      val json = Json.obj("code" -> "GBR")
      json.validate[Country].isError shouldBe true
    }

    "reject a country code with more characters" in {
      val json = Json.obj("code" -> "testing with new code")
      json.validate[Country].isError shouldBe true
    }

    "reject a missing country code" in {
      val json = Json.obj()
      json.validate[Country].isError shouldBe true
    }
  }
}

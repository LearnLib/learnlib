/* Copyright (C) 2013-2026 TU Dortmund University
 * This file is part of LearnLib <https://learnlib.de>.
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
/**
 * This package contains the abstract endpoint definitions for the benchmarking service. We need to split between api
 * (interfaces) and {@link de.learnlib.benchmarking/de.learnlib.benchmarking.impl impl} (implementations) because we
 * want to automatically generate HTTP clients for testing which requires the endpoint definitions to be interfaces.
 */
package de.learnlib.benchmarking.api;
